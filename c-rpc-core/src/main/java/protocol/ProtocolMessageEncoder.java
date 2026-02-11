package protocol;

import java.io.IOException;

import io.vertx.core.buffer.Buffer;
import serializer.Serializer;
import serializer.SerializerFactory;

//消息编码器
public class ProtocolMessageEncoder {
    //消息编码
        public static Buffer encode(protocolMessage<?> protocolMessage) throws IOException {
            if (protocolMessage == null || protocolMessage.getHeader() == null) {
                return Buffer.buffer();
            }
            protocolMessage.Header header = protocolMessage.getHeader();
            // 依次向缓冲区写入字节
            Buffer buffer = Buffer.buffer();
            buffer.appendByte(header.getMagic());
            buffer.appendByte(header.getVersion());
            buffer.appendByte(header.getSerializer());
            buffer.appendByte(header.getType());
            buffer.appendByte(header.getStatus());
            buffer.appendLong(header.getRequestId());
            // 获取序列化器
            protocolMessageSerializerEnum serializerEnum = protocolMessageSerializerEnum.getEnumByKey(header.getSerializer());
            if (serializerEnum == null) {
                throw new RuntimeException("序列化协议不存在");
            }
            Serializer serializer = SerializerFactory.getInstance(serializerEnum.getValue());
            System.out.println("序列化器获取成功");
            byte[] bodyBytes = serializer.serialize(protocolMessage.getBody());
            // 写入 body 长度和数据
            buffer.appendInt(bodyBytes.length);
            buffer.appendBytes(bodyBytes);
            return buffer;
        }
    }

