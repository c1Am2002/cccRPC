package bootstrap;
import annotation.RpcReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import proxy.ServiceProxyFactory;

import java.lang.reflect.Field;

/**
 * Rpc 服务消费者启动
 *
 */
@Slf4j
public class RpcConsumerBootstrap implements BeanPostProcessor {
        /**
         * Bean 初始化后执行，注入服务
         *
         * @param bean
         * @param beanName
         * @return
         * @throws BeansException
         */
        @Override
        public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
            System.out.println("boot开始");
            Class<?> beanClass = bean.getClass();
            // 遍历对象的所有属性
            Field[] declaredFields = beanClass.getDeclaredFields();
            for (Field field : declaredFields) {
                RpcReference rpcReference = field.getAnnotation(RpcReference.class);
                if (rpcReference != null) {
                    // 为属性生成代理对象
                    //获取这个服务的接口实现类属性(注解中的属性）
                    Class<?> interfaceClass = rpcReference.interfaceClass();
                    if (interfaceClass == void.class) {
                        interfaceClass = field.getType();
                    }
                    System.out.println("恺恺恺恺");
                    field.setAccessible(true);
                    System.out.println("调用动态代理");
                    System.out.println("asdadwad:" + interfaceClass.getName());
                    System.out.println("11212111:" + interfaceClass);
                    //针对这个属性是什么类进行动态代理 也就是这个类
                    Object proxyObject = ServiceProxyFactory.getProxy(interfaceClass);
                    System.out.println("asdadsa:" + proxyObject.getClass());
                    System.out.println("操你妈为什么卡这里了");
                    try {
                        field.set(bean, proxyObject);
                        field.setAccessible(false);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException("为字段注入代理对象失败", e);
                    }
                }
            }
            return BeanPostProcessor.super.postProcessAfterInitialization(bean, beanName);
        }

}
