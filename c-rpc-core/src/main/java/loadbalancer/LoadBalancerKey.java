package loadbalancer;

import lombok.Data;


//负载均衡器键常量名
public interface LoadBalancerKey {
    String ROUND_ROBIN = "roundRobin";
    String RANDOM = "random";
    String CONSISTENT_HASH = "consistentHash";
}
