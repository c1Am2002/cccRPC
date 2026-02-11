package loadbalancer;

import model.ServiceMetaInfo;

import java.util.List;
import java.util.Map;
import java.util.Random;

//随机负载均衡器
public class RandomLoadBalancer implements LoadBalancer{
    private final Random random =new Random();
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
        //生成一个0-（size-1）之间的一个整数
        return serviceMetaInfoList.get(random.nextInt(size));
    }
}
