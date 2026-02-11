package fault.tolerant;
//容错机制常量
public interface TolerantStrategyKeys {
    //服务降级
    String FAIL_BACK = "failBack";
    //快速失败
    String FAIL_FAST = "failFast";
    //静默容错
    String FAIL_SAFE = "failSafe";
    //故障转移
    String FAIL_OVER = "failOver";
}
