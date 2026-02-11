package annotation;

import constant.RpcConstant;
import fault.retry.RetryStrategyKeys;
import fault.tolerant.TolerantStrategyKeys;
import loadbalancer.LoadBalancer;
import loadbalancer.LoadBalancerKey;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface RpcReference {
    //服务接口类
    Class<?> interfaceClass() default void.class;
    //版本
    String serviceVersion() default RpcConstant.DEAFUT_SERVICE_VERSION;
    //负载均衡器
    String loadBalancer() default LoadBalancerKey.ROUND_ROBIN;
    //重试策略
    String retryStrategy() default RetryStrategyKeys.NO;
    //容错机制
    String tolerantStrategy() default TolerantStrategyKeys.FAIL_FAST;
    //模拟调用
    boolean mock() default false;
}
