import Application.RpcApplication;
import bootstrap.ProviderBootStrap;
import config.RegistryConfig;
import config.RpcConfig;
import model.ServiceMetaInfo;
import model.serviceRegisterInfo;
import registry.LocalRegistry;
import registry.Registry;
import registry.RegistryFactory;
import server.HttpServer;
import server.VerxHttpSercer;
import service.UserService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

//测试能不能自动读取配置
public class ProviderExample {
    public static void main(String[] args) {
//        //初始化rpc框架
//        RpcApplication.init();
//        //注册服务
//        String serviceName = UserService.class.getName();
//        LocalRegistry.registry(serviceName, UserServiceImpl.class);
//        //注册服务到服务中心
//        RpcConfig rpcConfig = RpcApplication.getRpcConfig();
//        RegistryConfig registryConfig = rpcConfig.getRegistryConfig();
//        Registry registry = RegistryFactory.getInstance(registryConfig.getRegistry());
//        ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
//        serviceMetaInfo.setServiceName(serviceName);
//        serviceMetaInfo.setServiceHost(rpcConfig.getServerHost());
//        serviceMetaInfo.setServicePort(rpcConfig.getServerPort());
//        try {
//            registry.registry(serviceMetaInfo);
//        } catch (ExecutionException e) {
//            throw new RuntimeException(e);
//        } catch (InterruptedException e) {
//            throw new RuntimeException(e);
//        }
//        //启动服务
//        HttpServer httpServer = new VerxHttpSercer();
//        //根据配置文件的参数创建端口
//        httpServer.doStart(RpcApplication.getRpcConfig().getServerPort());
        //要注册的服务
        List<serviceRegisterInfo<?>> serviceRegisterInfoList = new ArrayList<>();
        serviceRegisterInfo<UserService> serviceRegisterInfo = new serviceRegisterInfo(UserService.class.getName(), UserServiceImpl.class);
        serviceRegisterInfoList.add(serviceRegisterInfo);
        //服务提供者初始化
        ProviderBootStrap.init(serviceRegisterInfoList);
    }
}
