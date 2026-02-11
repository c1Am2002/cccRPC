package loadbalancer;

import model.ServiceMetaInfo;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

//轮询负载均衡器
public class RoundRobinLoadBalancer implements LoadBalancer{
    private final AtomicInteger index = new AtomicInteger(0);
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
        //这个会首先返回index%size的值，然后index+1
        int i = index.getAndIncrement() % size;
        return serviceMetaInfoList.get(i);
    }
}
