package com.example.taskmanager;

import com.example.taskmanager.security.bean.Role;
import com.example.taskmanager.security.bean.User;
import com.example.taskmanager.security.dao.RoleDao;
import com.example.taskmanager.security.dao.UserDao;
import com.example.taskmanager.security.service.facade.RoleService;
import com.example.taskmanager.security.service.facade.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@SpringBootApplication
public class TaskmanagerApplication {

    public static void main(String[] args) {
        SpringApplication.run(TaskmanagerApplication.class, args);
    }

    @Autowired
    private RoleDao roleDao;
    @Autowired
    private UserDao userDao;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Bean
    ApplicationRunner runner() {
        return args -> {

            createRolesIfNotExists();
            createUsersIfNotExists();
        };
    }

    private void createUsersIfNotExists() {
        createAdminIfNotExist();
        createProjectManagerIfNotExist();
        createUserIfNotExists();
    }

    private void createUserIfNotExists() {
        User foundedUser = userDao.findByEmail("user@gmail.com").orElse(null);
        if (foundedUser == null){
            User user = new User();
            user.setFirstName("user");
            user.setLastName("user");
            user.setEmail("user@gmail.com");
            user.setPassword(passwordEncoder.encode("user"));
            Optional<Role> adminRole = roleDao.findByName("USER");
            user.setRoles(new HashSet<>(List.of(adminRole.get())));
            userDao.save(user);
        }
    }

    private void createProjectManagerIfNotExist() {
        User foundedUser = userDao.findByEmail("projectManager@gmail.com").orElse(null);
        if (foundedUser == null){
            User user = new User();
            user.setFirstName("projectManager");
            user.setLastName("projectManager");
            user.setEmail("projectManager@gmail.com");
            user.setPassword(passwordEncoder.encode("projectManager"));
            Optional<Role> adminRole = roleDao.findByName("PROJECT_MANAGER");
            user.setRoles(new HashSet<>(List.of(adminRole.get())));
            userDao.save(user);
        }
    }

    private void createAdminIfNotExist() {
        User foundedUser = userDao.findByEmail("admin@gmail.com").orElse(null);
        if (foundedUser == null){
            User user = new User();
            user.setFirstName("admin");
            user.setLastName("admin");
            user.setEmail("admin@gmail.com");
            user.setPassword(passwordEncoder.encode("admin"));
            Optional<Role> adminRole = roleDao.findByName("ADMIN");
            user.setRoles(new HashSet<>(List.of(adminRole.get())));
            userDao.save(user);
        }
    }

    private void createRolesIfNotExists() {
        List<String> rolesName = List.of("ADMIN", "PROJECT_MANAGER", "USER");
        for (String role : rolesName) {
            Optional<Role> foundedRole = roleDao.findByName(role);
            foundedRole.ifPresentOrElse(role1 -> {

            }, () ->{
                Role roleToBeSave = new Role(role);
                roleDao.save(roleToBeSave);
            });

        }
    }
}
