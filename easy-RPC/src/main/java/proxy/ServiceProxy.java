package proxy;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import model.RpcRequest;
import model.RpcResponse;
import serializer.JDKserializer;
import serializer.Serializer;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
//JDK动态代理
//当用户调用某个接口的时候，会改为调用invoke方法，在invoke方法中，我们可以获取调用的方法信息，传入的参数列表，正好是我们服务提供者需要的参数
public class ServiceProxy implements InvocationHandler {
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        //指定代理器
        Serializer serializer = new JDKserializer();
        //创建请求
        RpcRequest rpcRequest = RpcRequest.builder()
                .serviceName(method.getDeclaringClass().getName())
                .methodName(method.getName())
                .parameterTypes(method.getParameterTypes())
                .args(args)
                .build();
        try {
            byte[] bytes = serializer.serialize(rpcRequest);
            //发送请求
            try(
                    HttpResponse httpResponse = HttpRequest.post("http://localhost:8080").body(bytes)
                            .execute()){
                byte[] byteRespone = httpResponse.bodyBytes();
                //反序列化
                RpcResponse rpcResponse = serializer.deserialize(byteRespone, RpcResponse.class);
                return rpcResponse.getData();
            }
        }catch (IOException e){
            e.printStackTrace();
        }
        return null;
    }
}
