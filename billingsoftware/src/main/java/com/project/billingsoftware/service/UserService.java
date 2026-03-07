package com.project.billingsoftware.service;

import com.project.billingsoftware.io.UserRequest;
import com.project.billingsoftware.io.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse createUser(UserRequest request);

    List<UserResponse> readUsers();

    void deleteUser(String id);
    String getUserRole(String email);
}
