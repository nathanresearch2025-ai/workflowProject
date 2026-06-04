package com.example.wf.service;

import com.example.wf.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private JdbcTemplate jdbc;

    private static final RowMapper<User> ROW = (rs, i) ->
            new User(rs.getString("user_id"), rs.getString("name"), rs.getString("role"));

    public List<User> listAll() {
        return jdbc.query("SELECT user_id, name, role FROM t_user ORDER BY user_id", ROW);
    }

    public User getById(String userId) {
        List<User> list = jdbc.query(
                "SELECT user_id, name, role FROM t_user WHERE user_id = ?", ROW, userId);
        if (list.isEmpty()) {
            throw new IllegalArgumentException("用户不存在: " + userId);
        }
        return list.get(0);
    }
}
