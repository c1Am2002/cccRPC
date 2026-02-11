package registry;

import config.RegistryConfig;
import model.ServiceMetaInfo;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutionException;

//注册中心接口，提供初始化，注册服务，注销服务，服务发现，服务销毁
public interface Registry {

    //初始化
    void init(RegistryConfig registryConfig);
    //注册服务(服务端调用）
    Boolean registry(ServiceMetaInfo serviceMetaInfo) throws ExecutionException, InterruptedException;
    //注销服务(服务端调用）
    Boolean unRegistry(ServiceMetaInfo serviceMetaInfo);
    //根据服务键名获取该服务对应的所有节点，消费端调用
    List<ServiceMetaInfo> serviceDiscover(String serviceKey);
    //服务销毁
    void destory();
    //服务提供者的心跳检测
    void heartBeat();
    //监听服务，当服务端发生变化时即时通知
    void watch(String serviceNodeKey);

}
