package fault.tolerant;

import Application.RpcApplication;
import cn.hutool.core.collection.CollUtil;
import config.RpcConfig;
import fault.retry.RetryStrategy;
import fault.retry.RetryStrategyFactory;
import loadbalancer.LoadBalancer;
import loadbalancer.LoadBalancerFactory;
import model.RpcRequest;
import model.RpcResponse;
import model.ServiceMetaInfo;
import server.tcp.VertTcpClient;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class FallOverTolerantStrategy implements tolerantStrategy{
    @Override
    public RpcResponse doTolerant(Map<String, Object> context, Exception e) {
        //获取其他节点调用
        RpcRequest request = (RpcRequest) context.get("request");
        List<ServiceMetaInfo> serviceMetaInfoList = (List<ServiceMetaInfo>) context.get("serviceMetaInfoList");
        ServiceMetaInfo serviceMetaInfo = (ServiceMetaInfo) context.get("selectServiceMateInfo");
        //移除失效的节点
        removeFailNode(serviceMetaInfo, serviceMetaInfoList);
        RpcConfig rpcConfig = RpcApplication.getRpcConfig();
        LoadBalancer loadBalancer = LoadBalancerFactory.getInstance(rpcConfig.getLoadBalancer());
        //将请求路径作为方法的参数
        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("methodName", request.getMethodName());
        RpcResponse rpcResponse = null;
        while(rpcResponse != null || !serviceMetaInfoList.isEmpty()){
            ServiceMetaInfo selectServiceMateInfo = loadBalancer.select(requestParams, serviceMetaInfoList);
            System.out.println("获取到的节点:" + selectServiceMateInfo);
            try {
                RetryStrategy retryStrategy = RetryStrategyFactory.getInstance(rpcConfig.getRetryStrategy());
                System.out.println("重试机制：" + retryStrategy);
                rpcResponse = retryStrategy.doRetry(() ->
                        VertTcpClient.doRequest(request, selectServiceMateInfo)
                );
                return rpcResponse;
            } catch (Exception ex) {
                //这个节点也不行 移除
                removeFailNode(selectServiceMateInfo, serviceMetaInfoList);
                throw new RuntimeException(ex);
            }
        }
        throw new RuntimeException("调用失败");
    }

    //下线无法调用的节点
    public void removeFailNode(ServiceMetaInfo failServiceMetaInfo, List<ServiceMetaInfo> serviceMetaInfoList){
        if(CollUtil.isNotEmpty(serviceMetaInfoList)){
            Iterator<ServiceMetaInfo> serviceMetaInfoIterator = serviceMetaInfoList.iterator();
            while(serviceMetaInfoIterator.hasNext()){
                ServiceMetaInfo next = serviceMetaInfoIterator.next();
                if(failServiceMetaInfo.GetServicePort().equals(next.GetServiceKey())){
                    serviceMetaInfoIterator.remove();
                }
            }
        }
    }
}
