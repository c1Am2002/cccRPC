package annotation;

import bootstrap.RpcConsumerBootstrap;
import bootstrap.RpcProviderBootstrap;
import bootstrap.rpcInitBootstrap;
import org.springframework.context.annotation.Import;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

//用于全局标识项目使用该rpc框架
@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Import({rpcInitBootstrap.class, RpcConsumerBootstrap.class, RpcProviderBootstrap.class})
public @interface EnableRPC {
    //需要启动rpc框架
    boolean needServer() default true;

}
