package fault.tolerant;

import model.RpcResponse;

import java.util.Map;
import java.util.Objects;

//容错策略
public interface tolerantStrategy {
    //容错
    RpcResponse doTolerant(Map<String, Object> context, Exception e);
}
