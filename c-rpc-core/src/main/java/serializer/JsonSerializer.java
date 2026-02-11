package serializer;


import com.fasterxml.jackson.databind.ObjectMapper;
import model.RpcRequest;
import model.RpcResponse;

import java.io.IOException;
import java.util.logging.Handler;

//json序列化
public class JsonSerializer implements Serializer{
    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    @Override
    public <T> byte[] serialize(T object) throws IOException {
        return OBJECT_MAPPER.writeValueAsBytes(object);
    }

    @Override
    public <T> T deserialize(byte[] bytes, Class<T> type) throws IOException {
        T obj = OBJECT_MAPPER.readValue(bytes, type);
        if(obj instanceof RpcRequest){
            return handleRequest((RpcRequest) obj, type);
        }
        if(obj instanceof RpcResponse){
            return handleResponse((RpcResponse) obj, type);
        }
        return obj;
    }

    private <T> T handleRequest(RpcRequest request, Class<T> type) throws IOException{
        Class<?>[] parameterTypes = request.getParameterTypes();
        Object[] args = request.getArgs();
        //循环处理每个请求的参数
        for(int i = 0;i< parameterTypes.length;i++)
        {
            Class<?> parameterType = parameterTypes[i];
            //如果类型不一样，就重新处理一下类型
            if(!parameterType.isAssignableFrom(args[i].getClass())){
                byte[] bytes = OBJECT_MAPPER.writeValueAsBytes(args[i]);
                args[i] = OBJECT_MAPPER.readValue(bytes, parameterType);
            }

        }
        return type.cast(request);
    }
    private <T> T handleResponse(RpcResponse rpcResponse, Class<T> type) throws IOException{
        byte[] bytes = OBJECT_MAPPER.writeValueAsBytes(rpcResponse.getData());
        rpcResponse.setData(OBJECT_MAPPER.readValue(bytes, rpcResponse.getDataType()));
        return type.cast(rpcResponse);

    }
}
