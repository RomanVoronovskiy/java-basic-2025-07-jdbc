package otus.example;


import otus.example.entity.User;
import otus.example.service.UserService;
import otus.example.service.UserServiceImpl;

import java.sql.SQLException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws SQLException {
        UserService userService = new UserServiceImpl();
        List<User> userList = userService.getAll();
        System.out.println("userList = " + userList);
        for (User user : userList) {
            System.out.println("пользователь = " + user + " является админом?" +
                    userService.isAdmin(user.getId()));
        }
    }
}