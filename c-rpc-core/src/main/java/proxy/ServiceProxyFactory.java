package proxy;

import Application.RpcApplication;
import config.RpcConfig;
import java.lang.reflect.Proxy;
public class ServiceProxyFactory {
    //根据服务类获取代理对象
//    public static <T> T getProxy(Class<T> seriviceClass){
//        //类加载器（seriviceClass.getClassLoader()）：通过传入的接口的类加载器，
//        // 确保代理对象和被代理的接口处于相同的类加载环境下，这样能正确加载相关的类和资源，避免类加载相关的问题，比如 ClassNotFoundException 等。
//        //new Class[]{seriviceClass}是传过来的一个数组，里面的每一个元素都是接口的名称
//        return (T) Proxy.newProxyInstance(seriviceClass.getClassLoader(), new Class[]{seriviceClass}, new ServiceProxy());
//    }
    public static <T> T getProxy(Class<T> seriviceClass){
        if(RpcApplication.getRpcConfig().isMock()){
            return getMockProxy(seriviceClass);
        }
        return (T) Proxy.newProxyInstance(seriviceClass.getClassLoader(), new Class[]{seriviceClass}, new ServiceProxy());
    }
    //根据服务类获取mock代理对象
    public static <T> T getMockProxy(Class<T> tClass){
        return (T) Proxy.newProxyInstance(tClass.getClassLoader(), new Class[]{tClass}, new MockServiceProxy());
    }
}
