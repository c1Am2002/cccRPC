package fault.tolerant;

import model.RpcResponse;

import java.util.Map;

//服务降级
public class FailBackTolerantStrategy implements tolerantStrategy{
    @Override
    public RpcResponse doTolerant(Map<String, Object> context, Exception e) {
        //todo 服务降级
        return null;
    }
}
