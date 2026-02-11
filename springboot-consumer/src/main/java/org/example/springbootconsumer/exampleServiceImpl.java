package org.example.springbootconsumer;

import annotation.RpcReference;
import model.User;
import org.springframework.stereotype.Service;
import service.UserService;

@Service
public class exampleServiceImpl {
    @RpcReference
    private UserService userService;

    public void test(){
        User user = new User();
        user.setName("张三");
        User user1 = userService.getUser(user);
        System.out.println("user1：" + user1.getName());
    }
}
