package proxy;
import model.User;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;

//通过JDK动态代理模拟调用
@Slf4j
public class MockServiceProxy implements InvocationHandler {
    //调用代理
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        //根据方法的返回值类型生成特定的默认对象
        Class<?> returnType = method.getReturnType();
        log.info("mock 动态代理" + method.getName());
        return getDefaultObject(returnType);
    }

    //生成指定类型的默认值对象
    private Object getDefaultObject(Class<?> tClass){
        //基本类型
        if(tClass.isPrimitive()){
            if(tClass == boolean.class){
                return false;
            }
            if(tClass == short.class){
                return (short) 0;
            }
            if(tClass == int.class){
                return (int) 0;
            }
            if(tClass == long.class){
                return (long) 0;
            }
        }
        //对象类型
//        if(tClass == User.class)
//        {
//            User user = new User();
//            return user;
//        }
        return null;
    }
}
