package serializer;

import spi.SpiLoader;

import java.util.HashMap;
import java.util.Map;

public class SerializerFactory {
    //序列化的映射，用于实现单例
    //硬编码存储
//    private static final Map<String, Serializer> KEY_SERIALIZER_MAP = new HashMap<String, Serializer>() {{
//        put(SerializerKey.jdk, new JDKserializer());
//        put(SerializerKey.json, new JsonSerializer());
//        put(SerializerKey.hessian, new HessianSerializer());
//        put(SerializerKey.kryo, new KryoSerializer());
//    }

//    };
    //使用静态代码块，工厂首次加载时就会调用load加载所有实现类
    static {
    SpiLoader.load(Serializer.class);
}
    //默认序列化器
    private static final Serializer DEFAULT_SERIALIZER = new JDKserializer();

    //获取实例
    public static Serializer getInstance(String key){
        //根据参数选择需要的实现类
        return SpiLoader.getInstance(Serializer.class, key);
    }

}
