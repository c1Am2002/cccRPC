package fault.tolerant;

import lombok.extern.slf4j.Slf4j;
import model.RpcResponse;

import java.util.Map;
//静默容错，也就是出现报错打印一条日志但是不做处理
@Slf4j
public class FailSafeTolerantStrategy implements tolerantStrategy{
    @Override
    public RpcResponse doTolerant(Map<String, Object> context, Exception e) {
        log.info("出现静默容错", e);
        return new RpcResponse();
    }
}
