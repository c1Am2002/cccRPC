import registry.LocalRegistry;
import server.HttpServer;
import server.VerxHttpSercer;
import service.UserService;

//启动类
public class EasyProviderExample {
    public static void main(String[] args) {
        //注册服务
        LocalRegistry.registry(UserService.class.getName(), UserServiceImpl.class);
        //启动web服务
        HttpServer httpServer = new VerxHttpSercer();
        httpServer.doStart(8080);
    }
}
