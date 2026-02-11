import bootstrap.ConsumerBootStrap;
import config.RpcConfig;
import model.User;
import proxy.ServiceProxyFactory;
import service.UserService;
import utils.ConfigUtils;

//测试能不能读取配置
public class ConsumerExample {
    public static void main(String[] args) {
//        RpcConfig rpcConfig= ConfigUtils.loadConfig(RpcConfig.class, "rpc");
//        System.out.println(rpcConfig);

//        UserService userService = ServiceProxyFactory.getProxy(UserService.class);
//        User user = new User();
//        user.setName("ccc");
//        User user1 = userService.getUser(user);
//        if(user1 != null){
//            System.out.println(user1.getName());
//        }else {
//            System.out.println("用户名为空");
//        }
//        short number = userService.getNumber();
//        System.out.println(number);
        //服务消费者初始化
        ConsumerBootStrap.init();
        //获取代理
        UserService userService = ServiceProxyFactory.getProxy(UserService.class);
        User user = new User();
        user.setName("ccc");
        User user1 = userService.getUser(user);
        if(user1 != null){
            System.out.println(user1.getName());
        }else {
            System.out.println("用户名为空");
        }

    }
}
