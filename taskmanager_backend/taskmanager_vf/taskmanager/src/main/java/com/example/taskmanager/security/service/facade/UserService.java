package com.example.taskmanager.security.service.facade;


import com.example.taskmanager.security.bean.Role;
import com.example.taskmanager.security.bean.User;
import com.example.taskmanager.security.dto.UserDto;
import jakarta.mail.MessagingException;

import java.util.List;
import java.util.Set;

public interface UserService {

    User loadUserByEmail(String email);

    UserDto createUser(UserDto userDto);

    User save(User user);

    User saveWithAssociatedEmployee(User user) throws MessagingException;

    User update(User user);

//    User updatedWithAssociatedEmployee(User user);

    void delete(Long id);

    User findById(Long id);

    List<User> findAll();

    void assignRoleToUser(String email, String roleName);

    User updatePassword(String email, String newPassword);


    User updatePasswordBasedOnCurrentPassword(String email, String currentPassword, String newPassword);

    List<User> findUsersByRoles(List<Role> roles);

    List<UserDto> getUsersByProjectId(Long projectId);
}
