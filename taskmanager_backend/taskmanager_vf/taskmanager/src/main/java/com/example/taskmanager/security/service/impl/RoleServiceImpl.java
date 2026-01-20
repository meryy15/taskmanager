package com.example.taskmanager.security.service.impl;

import com.example.taskmanager.security.bean.Role;
import com.example.taskmanager.security.dao.RoleDao;
import com.example.taskmanager.security.service.facade.RoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RoleServiceImpl implements RoleService {

    private RoleDao roleDao;

    public RoleServiceImpl(RoleDao roleDao) {
        this.roleDao = roleDao;
    }

    @Override
    public Role createRole(String roleName) {
        return roleDao.save(new Role(roleName));
    }

    @Override
    public Role findByName(String name) {
        return roleDao.findByName(name).
                orElseThrow(() -> new IllegalArgumentException("Role with name: " + name + " not found"));
    }

    @Override
    public Role save(Role role) {
        existingRole(role.getName());
        return roleDao.save(role);
    }

    @Override
    public Role update(Role role) {
        findByName(role.getName());
        return roleDao.save(role);
    }

    @Override
    public void delete(Long id) {
        findById(id);
        roleDao.deleteById(id);
    }

    @Override
    public Role findById(Long id) {
        return roleDao.findById(id).orElseThrow(() -> new IllegalArgumentException("Role with id: " + id + " not found"));
    }

    @Override
    public List<Role> findAll() {
        return roleDao.findAll();
    }

    @Override
    public void existingRole(String roleName) {
        roleDao.findByName(roleName).ifPresent(role -> {
            throw new IllegalArgumentException("Role with name: " + roleName + " not found");
        });
    }
}
