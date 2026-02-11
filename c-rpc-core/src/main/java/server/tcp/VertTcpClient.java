package server.tcp;

import Application.RpcApplication;
import cn.hutool.core.util.IdUtil;
import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetClient;
import io.vertx.core.net.NetClientOptions;
import io.vertx.core.net.NetSocket;
import model.RpcRequest;
import model.RpcResponse;
import model.ServiceMetaInfo;
import protocol.*;

import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
/**
 * Vertx TCP 请求客户端
 */
public class VertTcpClient {
        /**
         * 发送请求
         *
         * @param rpcRequest
         * @param serviceMetaInfo
         * @return
         * @throws InterruptedException
         * @throws ExecutionException
         */
        public static RpcResponse doRequest(RpcRequest rpcRequest, ServiceMetaInfo serviceMetaInfo) throws InterruptedException, ExecutionException {
            // 发送 TCP 请求
            Vertx vertx = Vertx.vertx();
//            NetClientOptions options = new NetClientOptions()
//                    .setConnectTimeout(5000); // 设置连接超时为5秒
//            NetClient netClient = vertx.createNetClient(options);
            NetClient netClient = vertx.createNetClient();
            CompletableFuture<RpcResponse> responseFuture = new CompletableFuture<>();
            netClient.connect(serviceMetaInfo.getServicePort(), serviceMetaInfo.getServiceHost(),
                    result -> {
                        if (!result.succeeded()) {
                            System.err.println("Failed to connect to TCP server");
                            return;
                        }
                        NetSocket socket = result.result();
                        // 发送数据
                        // 构造消息
                        protocolMessage<RpcRequest> protocolMessage = new protocolMessage<>();
                        protocolMessage.Header header = new protocolMessage.Header();
                        header.setMagic(protocolConstant.PROTOCOL_MAGIC);
                        header.setVersion(protocolConstant.PROTOCOL_VERSION);
                        System.out.println("常量1：" + RpcApplication.getRpcConfig().getSerializer());
                        System.out.println("常量2：" + protocolMessageSerializerEnum.getEnumByValue("jdk"));
                        System.out.println("changl1:" + protocolMessageSerializerEnum.getEnumByValue("jdk").getKey());
                        System.out.println("常量3:" + protocolMessageSerializerEnum.getEnumByValue("jdk").getValue());
                        header.setSerializer((byte) protocolMessageSerializerEnum.getEnumByValue(RpcApplication.getRpcConfig().getSerializer()).getKey());
                        header.setType((byte) protocolMessageTypeEnum.REQUEST.getKey());
                        // 生成全局请求 ID
                        header.setRequestId(IdUtil.getSnowflakeNextId());
                        protocolMessage.setHeader(header);
                        protocolMessage.setBody(rpcRequest);

                        // 编码请求
                        try {
                            System.out.println("aaaaaaaa");
                            Buffer encodeBuffer = ProtocolMessageEncoder.encode(protocolMessage);
                            System.out.println("bbbbbbbbbb");
                            socket.write(encodeBuffer);
                            System.out.println("cccccccccccc");
                        } catch (IOException e) {
                            throw new RuntimeException("协议消息编码错误");
                        }
                        System.out.println("编码完成");

                        // 接收响应
                        TcpBufferHandlerWrapper bufferHandlerWrapper = new TcpBufferHandlerWrapper(
                                buffer -> {
                                    try {
                                        protocolMessage<RpcResponse> rpcResponseProtocolMessage =
                                                (protocolMessage<RpcResponse>) ProtocolMessageDecoder.decode(buffer);
                                        responseFuture.complete(rpcResponseProtocolMessage.getBody());
                                        System.out.println("接收响应");
                                    } catch (IOException e) {
                                        throw new RuntimeException("协议消息解码错误");
                                    }
                                }
                        );
                        socket.handler(bufferHandlerWrapper);
                        System.out.println("处理完响应");

                    });
            System.out.println("为什么???????");
            RpcResponse rpcResponse = responseFuture.get();
            System.out.println("?????:" + rpcResponse);
            // 记得关闭连接
            netClient.close();
            System.out.println("已经关闭连接");
            System.out.println("返回的东想西想谢谢：" + rpcResponse.getData());
            return rpcResponse;
        }
    }


