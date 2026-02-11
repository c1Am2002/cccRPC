package server;

import io.vertx.core.Vertx;
import server.HttpServer;

public class VerxHttpSercer implements HttpServer {
    @Override
    public void doStart(int port) {
        //创建vertx容器
        Vertx vertx = Vertx.vertx();
        //创建http服务器
        io.vertx.core.http.HttpServer server = vertx.createHttpServer();
        //监听端口并处理请求
//        server.requestHandler(request -> {
//            //处理http请求
//            System.out.println("请求方法:" + request.method()+"  "+request.uri());
//            //发送http响应
//            request.response().putHeader("content-type","text/plain").end("hello from vert.x server");
//        });
        server.requestHandler(new HttpServerHandler());
        //启动服务器并监听指定端口
        server.listen(port,result ->{
            if(result.succeeded()){
                System.out.println("服务器已启动 端口是："+port);
            }else {
                System.out.println("服务器未启动:" + result.cause());
            }
        });
    }
}
