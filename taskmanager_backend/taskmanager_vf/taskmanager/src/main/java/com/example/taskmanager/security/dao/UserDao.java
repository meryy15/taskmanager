package com.example.taskmanager.security.dao;

import com.example.taskmanager.security.bean.Role;
import com.example.taskmanager.security.bean.User;
import org.springframework.data.domain.Example;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserDao extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);


    List<User> findUsersByRoles(List<Role> roles);
    List<User> findByRolesIn(List<Role> roles);


}