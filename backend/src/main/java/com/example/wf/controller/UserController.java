package com.example.wf.controller;

import com.example.wf.model.User;
import com.example.wf.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public List<User> list() {
        return userService.listAll();
    }

    @GetMapping("/{userId}")
    public User get(@PathVariable String userId) {
        return userService.getById(userId);
    }
}
