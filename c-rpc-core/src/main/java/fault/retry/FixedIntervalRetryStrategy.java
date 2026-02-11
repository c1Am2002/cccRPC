package fault.retry;

import com.github.rholder.retry.*;
import lombok.extern.slf4j.Slf4j;
import model.RpcResponse;

import java.util.concurrent.Callable;
import java.util.concurrent.TimeUnit;
@Slf4j
//重试2 固定时间间隔的重试
public class FixedIntervalRetryStrategy implements RetryStrategy{
    @Override
    public RpcResponse doRetry(Callable<RpcResponse> callable) throws Exception {
        /**
         * 重试
         *
         * @param callable
         * @return
         * @throws ExecutionException
         * @throws RetryException
         */
        Retryer<RpcResponse> retryer = RetryerBuilder.<RpcResponse>newBuilder()
                .retryIfExceptionOfType(Exception.class)
                .withWaitStrategy(WaitStrategies.fixedWait(3L, TimeUnit.SECONDS))
                .withStopStrategy(StopStrategies.stopAfterAttempt(3))
                .withRetryListener(new RetryListener() {
                    @Override
                    public <V> void onRetry(Attempt<V> attempt) {
                        log.info("重试次数 {}", attempt.getAttemptNumber());
                    }
                })
                .build();
        return retryer.call(callable);
    }

}

