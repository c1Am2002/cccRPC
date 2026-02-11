package loadbalancer;

import spi.SpiLoader;

//通过工厂模式，使用key利用spi机制获取负载均衡器实例
public class LoadBalancerFactory {
    static {
        SpiLoader.load(LoadBalancer.class);
    }
    //默认的负载均衡器对象
    private static final LoadBalancer DEFAULT_LOAD_BALANCER = new RoundRobinLoadBalancer();

    //获取实例
    public static LoadBalancer getInstance(String key){
        return SpiLoader.getInstance(LoadBalancer.class, key);
    }
}
