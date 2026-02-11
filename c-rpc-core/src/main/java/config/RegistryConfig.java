package config;

import lombok.Data;

/**
 * rpc框架注册配置中心
 */
@Data
public class RegistryConfig {
    //注册中心类别， 也就是使用什么作为注册中心
    private String registry = "etcd";
    //注册中心地址
    private String address = "http://localhost:2380";
    //用户名
    private String userName;
    //密码
    private String password;
    //超时时间，用于实现超时重传
    private Long timeOut = 10000L;

}
