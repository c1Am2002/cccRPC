package bootstrap;

import Application.RpcApplication;
import config.RegistryConfig;
import config.RpcConfig;
import io.vertx.core.Vertx;
import model.ServiceMetaInfo;
import model.serviceRegisterInfo;
import registry.LocalRegistry;
import registry.Registry;
import registry.RegistryFactory;
import server.tcp.VertTcpClient;
import server.tcp.VertTcpServer;

import java.util.List;
import java.util.concurrent.ExecutionException;

//服务提高者初始化
public class ProviderBootStrap {
    //初始化
    public static void init(List<serviceRegisterInfo<?>> serviceRegisterInfoList){
        //rpc框架初始哈(注册和配置中心）
        RpcApplication.init();
        //全局配置
        final RpcConfig rpcConfig = RpcApplication.getRpcConfig();
        //注册服务
        for(serviceRegisterInfo<?> serviceRegisterInfo:serviceRegisterInfoList){
            String serviceName = serviceRegisterInfo.getServiceName();
            //本地注册
            LocalRegistry.registry(serviceName, serviceRegisterInfo.getImplClass());
            //注册服务到注册中心
            RegistryConfig registryConfig = rpcConfig.getRegistryConfig();
            Registry instance = RegistryFactory.getInstance(registryConfig.getRegistry());
            ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
            serviceMetaInfo.setServiceName(serviceName);
            serviceMetaInfo.setServiceHost(rpcConfig.getServerHost());
            serviceMetaInfo.setServicePort(rpcConfig.getServerPort());
            try {
                instance.registry(serviceMetaInfo);
            } catch (InterruptedException|ExecutionException e) {
                throw new RuntimeException("注册服务失败");
            }

            //启动服务器
            VertTcpServer vertTcpServer = new VertTcpServer();
            vertTcpServer.doStart(rpcConfig.getServerPort());
        }
    }
}
