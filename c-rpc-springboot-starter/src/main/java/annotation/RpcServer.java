package annotation;

import constant.RpcConstant;
import org.springframework.stereotype.Component;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
//rpc服务提供者
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Component
public @interface RpcServer {
    //服务接口类
    Class<?> interfaceClass() default void.class;
    //版本
    String serviceVersion() default RpcConstant.DEAFUT_SERVICE_VERSION;
}
