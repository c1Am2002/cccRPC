package server.tcp;

import io.vertx.core.Vertx;
import io.vertx.core.buffer.Buffer;
import io.vertx.core.net.NetServer;
import server.HttpServer;

public class VertTcpServer implements HttpServer {
    private byte[] handleRequest(byte[] requestData){
        //编写处理请求的逻辑， 并封装响应结果
        //demo
        return "hello client".getBytes();
    }
    @Override
    public void doStart(int port) {
        //创建vertx实例
        Vertx vertx = Vertx.vertx();
        //创建tcp服务器
        NetServer server = vertx.createNetServer();
        //处理请求
//        server.connectHandler(socket -> {
//            //处理连接
//            socket.handler(buffer -> {
//                System.out.println("接收到的响应:" + buffer.toString());
//                //处理接收到的字节数组
//                byte[] requestData = buffer.getBytes();
//                //进行响应的操作，比如解析并处理请求，封装响应结果
//                byte[] responseData = handleRequest(requestData);
//                //发送响应
//                socket.write(Buffer.buffer(responseData));
//            });
//        });
        server.connectHandler(new TcpServerHander());

        //启动tcp服务器并监听指定端口
        server.listen(port, result ->{
            if(result.succeeded()){
                System.out.println("tcp server start at port:" + port);
            } else {
                System.out.println("Failed to start TCP server:" + result.cause());
            }
        });

    }

    public static void main(String[] args) {
        new VertTcpServer().doStart(8888);
    }
}
