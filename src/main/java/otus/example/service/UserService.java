package otus.example.service;

import otus.example.entity.User;

import java.util.List;

public interface UserService {
    /**
     *
     * @return список пользователей
     */
    List<User> getAll();


    boolean isAdmin(int userId);
}
