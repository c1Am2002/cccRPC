package protocol;

import cn.hutool.http.Header;
import lombok.*;

//协议消息的结构
@Data
@AllArgsConstructor
@NoArgsConstructor
public class protocolMessage<T> {



    //消息头
    private Header header;

    //消息体
    private T body;
    //协议消息头
    @Data
    public static class Header{
        //魔数
        private byte magic;
        //版本号
        private byte version;
        //序列化方法
        private byte serializer;
        //消息类型，请求还是响应
        private byte type;
        //状态
        private byte status;
        //请求id
        private Long requestId;
        //消息体长度
        private int bodyLength;
    }

}
