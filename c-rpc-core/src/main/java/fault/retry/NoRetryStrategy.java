package fault.retry;

import model.RpcResponse;

import java.util.concurrent.Callable;
//重试1 什么操作也不干
public class NoRetryStrategy implements RetryStrategy{
    @Override
    public RpcResponse doRetry(Callable<RpcResponse> callable) throws Exception {
       return callable.call();
    }
}
