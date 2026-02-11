package org.example.springbootprovider;

import annotation.RpcServer;
import model.User;
import org.springframework.stereotype.Service;
import service.UserService;
@Service
@RpcServer
public class UserServiceImpl implements UserService {
    @Override
    public User getUser(User user) {
        System.out.println("用户名:"+ user.getName());
        return user;
    }
}
