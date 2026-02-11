package loadbalancer;

import model.ServiceMetaInfo;

import java.util.List;
import java.util.Map;

//负载均衡通用接口
public interface LoadBalancer {
    //根据请求参数化和可用服务列表选择服务调用
    ServiceMetaInfo select(Map<String, Object> requestParams, List<ServiceMetaInfo> serviceMetaInfoList);
}
