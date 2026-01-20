package com.example.taskmanager.security.service.facade;


import com.example.taskmanager.security.bean.Role;

import java.util.List;

public interface RoleService {

    Role createRole(String roleName);
    Role findByName(String name);
    Role save(Role role);
    Role update(Role role);
    void delete(Long id);
    Role findById(Long id);
    List<Role> findAll();
     void existingRole(String roleName);

}
