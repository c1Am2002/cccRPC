package spi;




import cn.hutool.core.io.resource.InputStreamResource;
import cn.hutool.core.io.resource.ResourceUtil;
import lombok.extern.slf4j.Slf4j;
import serializer.Serializer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Slf4j
//SPi加载器
public class SpiLoader {
    //存储以及加载的类，接口名：key：实现类
    private static Map<String, Map<String, Class<?>>> loaderMap = new ConcurrentHashMap<>();
    //通过单例模式，防止重复new对象，类路径：实现类
    private static Map<String, Object> instanceCache = new ConcurrentHashMap<>();
    //系统spi目录
    private static final String RPC_SYSTEM_SPI_DIR = "META-INF/rpc/system/";
    //用户自定义spi目录
    private static final String RPC_CUSTOM_SPI_DIR = "META-INF/rpc/custom/";
    //扫描路径
    private static final String[] SCAN_DIRS = new String[] {RPC_SYSTEM_SPI_DIR, RPC_CUSTOM_SPI_DIR};
    //动态加载配置类
    private static final List<Class<?>> LOAD_CLASS_LIST = Arrays.asList(Serializer.class);
    //加载所有类型
    public static void loadAll(){
        log.info("加载所有spi");
        for(Class<?> aclass:LOAD_CLASS_LIST)
        {
            load(aclass);
        }
    }

    //获取某个接口的实例
    public static <T> T getInstance(Class<?> classz, String key){
         String name = classz.getName();
        System.out.println("name：" + name);
         Map<String, Class<?>> aClass = loaderMap.get(name);
        System.out.println("aclass:" + aClass);
         if(aClass == null)
         {
             throw new RuntimeException(String.format("spiload未加载 %s 的类型", name));
         }
         if(!aClass.containsKey(key)){
             throw new RuntimeException(String.format("apiload的 %s 不存在key=%s的类型", name, key));
         }
         //获取到要加载的实现类
         Class<?> aClass1 = aClass.get(key);
         //从实例缓存中加载指定类型的实例
         String name1 = aClass1.getName();
        System.out.println("xxxxxxxxxxxxxxxxxxx：" + name1);
        if(!instanceCache.containsKey(name1)){
            try {
                //创建对应的实例，并保存到map中
                instanceCache.put(name1, aClass1.newInstance());
            } catch (InstantiationException | IllegalAccessException e) {
                String errorMessage = String.format("%s 类实例化失败",aClass1.getName());
                throw new RuntimeException(errorMessage, e);
            }
        }
        System.out.println("获取完成");
        //return (T) instanceCache.get(aClass1);
        System.out.println("返回的东西:" + instanceCache.get(name1));
        return (T) instanceCache.get(name1);
    }

    //加载某个配置类
    public static Map<String, Class<?>> load(Class<?> loadclass){
        log.info("加载类型为{}的spi", loadclass.getName());
        //扫描路径，用户自定义的spi优先级高于系统的spi
        Map<String, Class<?>> keyClassMap = new HashMap<>();
        for(String dir:SCAN_DIRS){
            List<URL> resource = ResourceUtil.getResources(dir+loadclass.getName());
            for(URL resourc:resource){
                try {
                    InputStreamReader inputStreamReader = new InputStreamReader(resourc.openStream());
                    BufferedReader bufferedReader = new BufferedReader(inputStreamReader);
                    String line;
                    while((line = bufferedReader.readLine()) != null){
                        String[] strArrys = line.split("=");
                        if(strArrys.length>1){
                            String key = strArrys[0];
                            System.out.println("key:" + key);
                            String className = strArrys[1];
                            System.out.println("classNAme:" + className);
                            keyClassMap.put(key, Class.forName(className));
                            System.out.println("666:" + keyClassMap.get(key));
                        }
                    }
                } catch (IOException | ClassNotFoundException e) {
                    log.info("spi资源加载失败",e);
                }
            }
        }
        System.out.println("111111:" + loadclass.getName());
        System.out.println("222222:" + keyClassMap);
        loaderMap.put(loadclass.getName(), keyClassMap);
        System.out.println("map:" + loaderMap);
        return keyClassMap;
    }
}
