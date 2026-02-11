package Application;

import config.RegistryConfig;
import config.RpcConfig;
import constant.RpcConstant;
import lombok.extern.slf4j.Slf4j;
import registry.Registry;
import registry.RegistryFactory;
import utils.ConfigUtils;

@Slf4j
//rpc框架应用，相当于holder，存放了全局用到的变量，双检索单例模式实现,只用读取一次配置，之后的请求都会打到这个对象
public class RpcApplication {
    private static volatile RpcConfig rpcConfig;
    //框架初始化，支持自定义配置
    public static void init(RpcConfig rpcCon){
        rpcConfig = rpcCon;
        log.info("rpc 初始化方法 , config={}", rpcCon.toString());
        //注册中心初始化
        RegistryConfig registryConfig = rpcConfig.getRegistryConfig();
        Registry registry = RegistryFactory.getInstance(registryConfig.getRegistry());
        registry.init(registryConfig);
        log.info("注册中心初始化方法， config={}", registryConfig);
        //创建并注册shutdownhook， jvm结束是执行操作
        Runtime.getRuntime().addShutdownHook(new Thread(registry::destory));
    }
    //初始化,加载配置文件中的数据
    public static void init(){
        RpcConfig rpcConfig1;
        try {
            rpcConfig1 = ConfigUtils.loadConfig(RpcConfig.class, RpcConstant.DEAFUT_CONFIG_PREFIX);
        } catch (Exception e)
        {
            //加载失败使用默认值
            rpcConfig1 = new RpcConfig();
        }
        init(rpcConfig1);
    }
    //获取配置
    public static RpcConfig getRpcConfig(){
        if(rpcConfig == null){
            synchronized (RpcConfig.class){
                if (rpcConfig == null){
                    init();
                }
            }
        }
        return rpcConfig;
    }
}
