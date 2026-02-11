package fault.retry;

import model.RpcResponse;

import java.util.concurrent.Callable;

//重试机制
public interface RetryStrategy {
    //重试
    RpcResponse doRetry(Callable<RpcResponse> callable) throws Exception;
}
