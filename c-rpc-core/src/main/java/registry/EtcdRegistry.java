package registry;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ConcurrentHashSet;
import cn.hutool.cron.CronUtil;
import cn.hutool.cron.task.Task;
import cn.hutool.json.JSONUtil;
import config.RegistryConfig;
import io.etcd.jetcd.*;


import io.etcd.jetcd.options.GetOption;
import io.etcd.jetcd.options.PutOption;
import io.etcd.jetcd.watch.WatchEvent;
import model.ServiceMetaInfo;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

public class EtcdRegistry implements Registry{
    private Client client;
    private KV kvClient;
    //根节点
    private static final String ETCD_ROOT_PATH = "/rpc/";
    //本机注册的节点key集合，维护续期
    private final Set<String> localRegisterNodeKeySet = new HashSet<>();
    //本地缓存
    private final RegistryServiceCache registryServiceCache = new RegistryServiceCache();
    //正在监听的key集合，通过concurrentHashset防止冲突
    private final Set<String> watchingKeySet = new ConcurrentHashSet<>();

    @Override
    //registryConfig.getAddress()
    public void init(RegistryConfig registryConfig) {
        client = Client.builder().endpoints(registryConfig.getAddress())
                .connectTimeout(Duration.ofMillis(registryConfig.getTimeOut()))
                .build();
        kvClient = client.getKVClient();
        //初始化时就启动定时任务
        heartBeat();

    }

    @Override
    public Boolean registry(ServiceMetaInfo serviceMetaInfo) throws ExecutionException, InterruptedException {
        //创建lease客户端
        Lease leaseClient = client.getLeaseClient();
        //使用30秒的租约
        long id = leaseClient.grant(30).get().getID();
        //创建键值对,由于存放在etcd， 然后etcd需要序列字节作为参数，所以将key-value序列化后存放
        String serviceKey = ETCD_ROOT_PATH + serviceMetaInfo.GetServicePort();
        ByteSequence key = ByteSequence.from(serviceKey, StandardCharsets.UTF_8);
        System.out.println("存放的键"+ key.toString());
        ByteSequence value = ByteSequence.from(JSONUtil.toJsonStr(serviceMetaInfo), StandardCharsets.UTF_8);
        System.out.println("存放的值:" + value);
        //键值对关联租约
        PutOption optionId = PutOption.builder().withLeaseId(id).build();
        //存放进入客户端
        kvClient.put(key, value, optionId).get();
        //节点信息存放到本地的已注册的服务的map
        localRegisterNodeKeySet.add(serviceKey);
        return true;
    }

    @Override
    public Boolean unRegistry(ServiceMetaInfo serviceMetaInfo) {
        kvClient.delete(ByteSequence.from(ETCD_ROOT_PATH+ serviceMetaInfo.GetServicePort(), StandardCharsets.UTF_8));
        //节点信息从map中删除
        localRegisterNodeKeySet.remove(ETCD_ROOT_PATH + serviceMetaInfo.GetServicePort());
        return true;
    }

    @Override
    public List<ServiceMetaInfo> serviceDiscover(String serviceKey) {
        //优先从缓存中获取，没有再去访问注册中心
        List<ServiceMetaInfo> Caches = registryServiceCache.readCache();
        if(Caches != null){
            return Caches;
        }
        System.out.println(Caches);
        //搜索前缀
        System.out.println("还没结束");
        String key = ETCD_ROOT_PATH + serviceKey + "/";
        try {
            //前缀查询, isPrefix(true)表明是前缀查询
            GetOption getOption = GetOption.builder().isPrefix(true).build();
            System.out.println("查询");
                List<KeyValue> keyValues = kvClient.
                        get(ByteSequence.from(key, StandardCharsets.UTF_8), getOption).
                        get().
                        getKvs();
            System.out.println("keyVlues:" + keyValues);
            System.out.println("获取到的键：" + keyValues.get(0).getKey());
            System.out.println("获取到的值：" + keyValues.get(0).getValue());
                //解析服务信息
                List<ServiceMetaInfo> serviceMetaInfoList = keyValues.stream().map(keyValue -> {
                    String keys = keyValue.getKey().toString(StandardCharsets.UTF_8);
                    //监听key的变化
                    System.out.println("开始监听");
                    watch(keys);
                    String value = keyValue.getValue().toString(StandardCharsets.UTF_8);
                    return JSONUtil.toBean(value, ServiceMetaInfo.class);
                }).collect(Collectors.toList());
                //写入缓存
            System.out.println("开始写入缓存");
                registryServiceCache.writeCache(serviceMetaInfoList);
            System.out.println("缓存写入成功");
                return serviceMetaInfoList;
        } catch (ExecutionException|InterruptedException e) {
            throw  new RuntimeException("获取失败");
        }

    }

    @Override
    public void destory() {
        //遍历所有节点一一下线
        for(String key:localRegisterNodeKeySet){
            try {
                kvClient.delete(ByteSequence.from(key, StandardCharsets.UTF_8)).get();
            } catch (ExecutionException|InterruptedException e) {
                throw new RuntimeException(key + "节点下线失败" +e);
            }
        }
        //释放资源
        if(kvClient != null)
        {
            kvClient.close();
        }
        if (client != null){
            client.close();
        }

    }

    @Override
    public void heartBeat() {
        //10s续签一次
        CronUtil.schedule("0/10 * * * * *", new Task() {
            @Override
            public void execute() {
                //遍历本注册中心的所有key
                for(String key:localRegisterNodeKeySet){
                    try {
                        List<KeyValue> keyValues = kvClient.get(ByteSequence.from(key, StandardCharsets.UTF_8))
                                .get()
                                .getKvs();
                        //该节点已过期，不做处理，需要重启服务
                        if(CollUtil.isEmpty(keyValues)){
                            continue;
                        }
                        //节点未过期，重新注册
                        KeyValue keyValue = keyValues.get(0);
                        String value = keyValue.getValue().toString(StandardCharsets.UTF_8);
                        ServiceMetaInfo serviceMetaInfo = JSONUtil.toBean(value, ServiceMetaInfo.class);
                        registry(serviceMetaInfo);
                    } catch (InterruptedException|ExecutionException e) {
                        throw new RuntimeException(key + "续签失败:" + e);
                    }
                }
            }
        });
        //使用秒级别的定时任务
        CronUtil.setMatchSecond(true);
        CronUtil.start();

    }

    @Override
    public void watch(String serviceNodeKey) {
        Watch watchClient = client.getWatchClient();
        //之前未被监听，现在开始监听
        boolean watchKey = watchingKeySet.add(serviceNodeKey);
        if(watchKey){
            watchClient.watch(ByteSequence.from(serviceNodeKey, StandardCharsets.UTF_8), Response->{
                for(WatchEvent event:Response.getEvents()){
                    switch (event.getEventType()){
                        //key删除时触发
                        case DELETE:
                            //清理注册服务的缓存
                            registryServiceCache.clearCache();
                            break;
                        case PUT:
                        default:
                            break;
                    }
                }
            });
        }
    }
}
