package registry;

import fault.retry.RetryStrategy;
import spi.SpiLoader;

//注册中心工厂，用于获取注册中心对象
public class RegistryFactory {
    //通过spi机制动态的获取对象
    static {
        SpiLoader.load(Registry.class);
    }
    //指定默认的注册中心对象
    private static final Registry DEFAULT_REGISTRY = new EtcdRegistry();
    //获取指定的对象
    public static Registry getInstance(String key){

        return SpiLoader.getInstance(Registry.class, key);
    }
}
