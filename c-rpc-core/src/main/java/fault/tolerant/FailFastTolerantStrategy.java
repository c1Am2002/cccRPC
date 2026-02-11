package fault.tolerant;

import model.RpcResponse;

import java.util.Map;
//快速失败
public class FailFastTolerantStrategy implements tolerantStrategy{
    @Override
    public RpcResponse doTolerant(Map<String, Object> context, Exception e) {
        throw new RuntimeException("服务出错:" + e);
    }
}
