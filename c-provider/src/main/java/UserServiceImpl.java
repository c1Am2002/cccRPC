import model.User;
import service.UserService;

public class UserServiceImpl implements UserService {
    @Override
    public User getUser(User user) {
        System.out.println("用户名是："+user.getName());
        return user;
    }
}
