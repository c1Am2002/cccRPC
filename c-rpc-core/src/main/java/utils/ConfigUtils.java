package utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.setting.dialect.Props;
import serializer.Serializer;

//读取配置并返回对象， 由于是工具类，所以需要尽量减少于业务代码的强绑定
public class ConfigUtils {
    //加载配置类
    public static <T> T loadConfig(Class<T> tClass, String prefix){
        return loadConfig(tClass, prefix, "");
    }
    //加载配置类， 支持区分环境
    public static <T> T loadConfig(Class<T> tClass, String prefix, String enviroment){
        StringBuilder stringBuilder = new StringBuilder("application");
        if(StrUtil.isNotBlank(enviroment)){
            stringBuilder.append("-").append(enviroment);
        }
        stringBuilder.append(".properties");
        //stringBuilder.append(".yml");
        //读取配置文件
        Props props = new Props(stringBuilder.toString());
        return props.toBean(tClass, prefix);
    }
}
