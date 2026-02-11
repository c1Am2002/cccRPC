import model.User;
import proxy.ServiceProxyFactory;
import service.UserService;

//启动类
public class EasyConsumerExample {
    public static void main(String[] args){
        //静态代理
        //UserService userService = new UserServiceProxy();
        //动态代理
        UserService userService1 = ServiceProxyFactory.getProxy(UserService.class);
        User user = new User();
        user.setName("张三");
        User user1 = userService1.getUser(user);
        if(user1 != null)
        {
            System.out.println(user1.getName());
        }
        else {
            System.out.println("用户为空");
        }
    }
}
