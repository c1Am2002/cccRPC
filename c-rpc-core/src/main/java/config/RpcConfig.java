package config;

import fault.retry.RetryStrategyKeys;
import fault.tolerant.TolerantStrategyKeys;
import loadbalancer.LoadBalancer;
import loadbalancer.LoadBalancerKey;
import lombok.Data;
import serializer.SerializerKey;

//rpc框架配置,如果消费者的配置加载失败，就使用默认配置·,这也是服务提供者的配置类
@Data
public class RpcConfig {
    //名称
    private String name = "ccccc";
    //版本
    private String version = "0.1";
    //服务器主机名
    private String serverHost = "localhost";
    //服务器端口号
    private Integer serverPort = 8080;
    //模拟调用
    private boolean mock = false;
    //序列化器
    private String serializer = SerializerKey.JDK;
    //注册中心配置
    private RegistryConfig registryConfig = new RegistryConfig();
    //负载均衡器
    private String loadBalancer = LoadBalancerKey.ROUND_ROBIN;
    //重试策略
    private String retryStrategy = RetryStrategyKeys.NO;
    //容错机制
    private String tolerantStrategy = TolerantStrategyKeys.FAIL_FAST;
}
