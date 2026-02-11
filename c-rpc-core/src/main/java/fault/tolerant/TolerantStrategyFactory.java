package fault.tolerant;

import fault.retry.NoRetryStrategy;
import fault.retry.RetryStrategy;
import spi.SpiLoader;

public class TolerantStrategyFactory {
    static {
        SpiLoader.load(tolerantStrategy.class);
    }
    //默认容错
    private static final tolerantStrategy DEFAULT_TOLERANT_STRATEGY = new FailFastTolerantStrategy();
    //获取实例
    public static tolerantStrategy getInstance(String key){
        return SpiLoader.getInstance(tolerantStrategy.class, key);
    }
}
