package model;

import cn.hutool.core.util.StrUtil;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Data
//服务元信息，也就是注册信息
public class ServiceMetaInfo {
    //服务名称
    private String ServiceName;
    //服务版本号
    private String ServiceVersion = "1.0";
    //服务ip
    private String ServiceHost;
    //服务端口
    private Integer ServicePort;

    public Integer getServicePort() {
        return ServicePort;
    }

    public void setServicePort(Integer servicePort) {
        ServicePort = servicePort;
    }

    //获取服务健名
    public String GetServiceKey(){
        return String.format("%s : %s", ServiceName, ServiceVersion);
    }

    //获取服务器注册节点键名
    public String GetServicePort()
    {
        return String.format("%s/%s : %S", GetServiceKey(), ServiceHost, ServicePort);
        //ServiceName:ServiceVersion/ServiceHost:ServicePort
    }
    //获取完整的服务地址
    public String getServiceAddres(){
        if(!StrUtil.contains("http", ServiceHost)){
            return String.format("http://%s:%s", ServiceHost, ServicePort);
        }
        return String.format("%s:%s", ServiceHost, ServicePort);
    }
}
