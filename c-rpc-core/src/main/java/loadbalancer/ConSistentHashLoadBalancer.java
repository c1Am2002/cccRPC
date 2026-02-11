package loadbalancer;

import model.ServiceMetaInfo;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

//一致性哈希负载均衡器
public class ConSistentHashLoadBalancer implements LoadBalancer{
    //一致性哈希环，用于存放虚拟节点,选用teemap的原因是它会根据键自动排序
    private final TreeMap<Integer, ServiceMetaInfo> virtualNodes = new TreeMap<>();
    //虚拟节点数
    private static final int virtual_nodes_num = 100;
    @Override
    public ServiceMetaInfo select(Map<String, Object> requestParams, List<ServiceMetaInfo> serviceMetaInfoList) {
        if(serviceMetaInfoList.isEmpty()){
            return null;
        }
        //只有一个可用服务，直接调用就行了
        int size = serviceMetaInfoList.size();
        if(size == 1){
            return serviceMetaInfoList.get(0);
        }
        //构建哈希换，每次调用都重新构建哈希环，这是为了能即使的获取节点的下线情况
        for(ServiceMetaInfo serviceMetaInfo: serviceMetaInfoList){
            for(int i = 0;i<virtual_nodes_num;i++){
                int hash = getHash(serviceMetaInfo.getServiceAddres() + "#" + i);
                virtualNodes.put(hash, serviceMetaInfo);
            }
        }
        //获取请求参数的哈希值
        int hash = getHash(requestParams);
        //返回哈希环上对应的服务器,选择最近且大于等于哈希值的服务器
        Map.Entry<Integer, ServiceMetaInfo> entry = virtualNodes.ceilingEntry(hash);
        if(entry == null){
            //如果没有就返回首节点
            entry = virtualNodes.firstEntry();
        }
        return entry.getValue();
    }

    //哈希算法
    private int getHash(Object key){
        return key.hashCode();
    }
}
