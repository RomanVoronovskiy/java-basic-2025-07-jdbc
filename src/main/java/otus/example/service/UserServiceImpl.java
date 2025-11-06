package otus.example.service;

import otus.example.entity.Role;
import otus.example.entity.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserServiceImpl implements UserService {
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/otus-db";
    private static final String DB_USER = "admin";
    private static final String DB_PAS = "password";

    private static final String USER_QUERY = "select * from users;";
    private static final String USER_ROLE_QUERY = """
            select r.id, r.name from "role" r
                join users_to_role ur on r.id = ur.role_id
                where ur.user_id = ?
            """;

    private static final String IS_ADMIN_QUERY = """
            select count(1) from "role" r
            join users_to_role ur on r.id = ur.role_id
            where ur.user_id = ? and r.name = 'admin'
            """;

    private final Connection connection;

    public UserServiceImpl() throws SQLException {
        connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PAS);
    }

    @Override
    public List<User> getAll() {
        List<User> allUsers = new ArrayList<>();
        try (Statement statement = connection.createStatement()) {
            try (ResultSet rs = statement.executeQuery(USER_QUERY)) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String password = rs.getString(2);
                    String email = rs.getString(3);
                    User currentUser = new User(id, password, email);
                    allUsers.add(currentUser);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        try (PreparedStatement ps = connection.prepareStatement(USER_ROLE_QUERY)) {
            for (User user : allUsers) {
                ps.setInt(1, user.getId());
                List<Role> roles = new ArrayList<>();
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        int id = rs.getInt(1);
                        String name = rs.getString(2);
                        Role currentRole = new Role(id, name);
                        roles.add(currentRole);
                    }
                }
                user.setRoles(roles);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return allUsers;
    }

    @Override
    public boolean isAdmin(int userId) {
        int flag = 0;
        try (PreparedStatement ps = connection.prepareStatement(IS_ADMIN_QUERY)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    flag = rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        return flag == 1;
    }
}
