package proxy;

import Application.RpcApplication;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import config.RpcConfig;
import constant.RpcConstant;
import fault.retry.RetryStrategy;
import fault.retry.RetryStrategyFactory;
import fault.tolerant.TolerantStrategyFactory;
import fault.tolerant.tolerantStrategy;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetClient;
import loadbalancer.LoadBalancer;
import loadbalancer.LoadBalancerFactory;
import model.RpcRequest;
import model.RpcResponse;
import model.ServiceMetaInfo;
import protocol.*;
import registry.Registry;
import registry.RegistryFactory;
import serializer.JDKserializer;
import serializer.Serializer;
import serializer.SerializerFactory;
import server.tcp.VertTcpClient;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.CompletableFuture;

//JDK动态代理
//当用户调用某个接口的时候，会改为调用invoke方法，在invoke方法中，我们可以获取调用的方法信息，传入的参数列表，正好是我们服务提供者需要的参数
public class ServiceProxy implements InvocationHandler {
    @Override
    //proxy是代理对象本身 method是被调用的方法 args是调用方法传递的参数
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        //指定序列化器
        System.out.println("代理器:" + RpcApplication.getRpcConfig().getSerializer());
        //final Serializer serializer = SerializerFactory.getInstance(RpcApplication.getRpcConfig().getSerializer());
        System.out.println("代理器选择完成");
        //创建请求
        String serviceName = method.getDeclaringClass().getName();
        System.out.println("请求方法:" + method);
        System.out.println("请求服务：" + serviceName);
        System.out.println("传递的参数" + Arrays.toString(args));
        RpcRequest rpcRequest = RpcRequest.builder()
                .serviceName(serviceName)
                .methodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args)
                .build();
        System.out.println("请求创建完成");
            //从服务中心获取服务提供者请求地址
            RpcConfig rpcConfig = RpcApplication.getRpcConfig();
        System.out.println("cccc0");
            Registry registry = RegistryFactory.getInstance(rpcConfig.getRegistryConfig().getRegistry());
        System.out.println("代理完成踩踩踩");
            ServiceMetaInfo serviceMetaInfo = new ServiceMetaInfo();
            serviceMetaInfo.setServiceName(serviceName);
            serviceMetaInfo.setServiceVersion(RpcConstant.DEAFUT_SERVICE_VERSION);
        System.out.println("即将获取服务列表");
            List<ServiceMetaInfo> serviceMetaInfoList = registry.serviceDiscover(serviceMetaInfo.GetServiceKey());
        System.out.println("空");
        System.out.println("获取服务列表");
            if(CollUtil.isEmpty(serviceMetaInfoList)){
                throw new RuntimeException("没有发现服务");
            }
            //使用列表中的第一个
            //ServiceMetaInfo selectServiceMateInfo = serviceMetaInfoList.get(0);
        System.out.println("ccc1");
            LoadBalancer loadBalancer = LoadBalancerFactory.getInstance(rpcConfig.getLoadBalancer());
            //将请求路径作为方法的参数
            Map<String, Object> requestParams = new HashMap<>();
            requestParams.put("methodName", rpcRequest.getMethodName());
            ServiceMetaInfo selectServiceMateInfo = loadBalancer.select(requestParams, serviceMetaInfoList);
            //rpc请求
            //使用重试机制
        RpcResponse rpcResponse = new RpcResponse();
        try{
            RetryStrategy retryStrategy= RetryStrategyFactory.getInstance(rpcConfig.getRetryStrategy());
            System.out.println("重试机制：" + retryStrategy);
            rpcResponse= retryStrategy.doRetry(() ->
                    VertTcpClient.doRequest(rpcRequest, selectServiceMateInfo)
            );
        } catch (IOException e){
            //容错机制
            tolerantStrategy tolerantStrategy = TolerantStrategyFactory.getInstance(rpcConfig.getTolerantStrategy());
            Map<String, Object> tolerantMAp = new HashMap<>();
            tolerantMAp.put("request", rpcRequest);
            tolerantMAp.put("selectServiceMateInfo", selectServiceMateInfo);
            tolerantMAp.put("serviceMetaInfoList", serviceMetaInfoList);
            rpcResponse = tolerantStrategy.doTolerant(tolerantMAp, e);
        }
        return rpcResponse.getData();
    }
}
