package edu.scau.forestproject.service;

import edu.scau.forestproject.pojo.LoginInfo;
import edu.scau.forestproject.pojo.user.User;

public interface UserService {

    LoginInfo login(User user);

    void deleteUser(Integer id);

    void registerUser(User user);
}
