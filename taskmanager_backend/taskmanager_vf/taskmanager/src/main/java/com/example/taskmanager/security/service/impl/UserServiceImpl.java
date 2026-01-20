package com.example.taskmanager.security.service.impl;


import com.example.taskmanager.model.dto.ProjectDto;
import com.example.taskmanager.model.entity.Notification;
import com.example.taskmanager.security.bean.Role;
import com.example.taskmanager.security.bean.User;
import com.example.taskmanager.security.dao.UserDao;
import com.example.taskmanager.security.dto.RoleDto;
import com.example.taskmanager.security.dto.UserDto;
import com.example.taskmanager.security.service.facade.RoleService;
import com.example.taskmanager.security.service.facade.UserService;
import com.example.taskmanager.security.transformer.UserTransformer;
import com.example.taskmanager.security.utils.SecurityUtil;
import com.example.taskmanager.service.NotificationService;
import com.example.taskmanager.service.ProjectService;
import jakarta.mail.MessagingException;
import jakarta.persistence.EntityManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final UserTransformer userTransformer;
    private final ProjectService projectService;

    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;
    public UserServiceImpl(UserDao userDao, RoleService roleService,
                           PasswordEncoder passwordEncoder, EntityManager entityManager, NotificationService notificationService,UserTransformer userTransformer,
                           ProjectService projectService) {
        this.userDao = userDao;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
        this.notificationService = notificationService;
        this.userTransformer= userTransformer;
        this.projectService=projectService;
    }

    @Override
    public User loadUserByEmail(String email) {
        return userDao.findByEmail(email).orElse(null);
    }

    @Transactional
    @Override
    public UserDto createUser(UserDto userDto) {
        User userEntity = userTransformer.toEntity(userDto);
        if (userEntity.getRoles() != null && !userEntity.getRoles().isEmpty()) {
            Set<Role> roles = new HashSet<>();
            for (RoleDto roleDto : userDto.getRoleDtos()) {
                Role role = roleService.findByName(roleDto.getName());
                if (role != null) {
                    roles.add(role);
                } else {
                    throw new IllegalArgumentException("Role with name: " + roleDto.getName() + " not found");
                }
            }
            userEntity.setRoles(roles);
        }
        if (userEntity.getPassword() != null) {
            userEntity.setPassword(passwordEncoder.encode(userEntity.getPassword()));
        } else {
            throw new IllegalArgumentException("Password cannot be null");
        }

        User savedUser = userDao.save(userEntity);
        return userTransformer.toDto(savedUser);
    }

    @Override
    public User save(User user) {
        findByEmail(user.getEmail());
        return userDao.save(user);
    }

    @Override
    @Transactional
    public User saveWithAssociatedEmployee(User user) throws MessagingException {
        findByEmail(user.getEmail());
        String password = SecurityUtil.generatePassword();
        user.setPassword(passwordEncoder.encode(password));
        Set<Role> roles = new HashSet<>();
        for (Role role : user.getRoles()) {
            Optional<Role> userRole = Optional.ofNullable(roleService.findByName(role.getName()));
            userRole.ifPresent(roles::add);
        }
        user.setRoles(roles);
        User savedUser = userDao.save(user);


        return savedUser;
    }

    @Override
    public void delete(Long id) {
        findById(id);
        List<Notification> notificationsByUserId = notificationService.getNotificationsByUserId(id);
        if (!notificationsByUserId.isEmpty()){
            notificationsByUserId.stream().map(Notification::getId).forEach(notificationService::deleteNotification);
        }
        userDao.deleteById(id);
    }

    @Override
    public User findById(Long id) {
        return userDao.findById(id).orElseThrow(() -> new IllegalArgumentException("User with id: "+ id+ " not found"));
    }

    @Override
    public List<User> findAll() {
        return userDao.findAll();
    }

    private void findByEmail(String email) {
        userDao.findByEmail(email).ifPresent(user -> {
            throw new IllegalArgumentException("User with email: "+ email+ " Already exist");
        });
    }

    @Override
    @Transactional
    public void assignRoleToUser(String email, String name) {
        User user = loadUserByEmail(email);
        if (user == null) {

            throw new IllegalArgumentException("User not found");
        }
        Role role = roleService.findByName(name);
        if (role == null) {

            throw new IllegalArgumentException("Role not found");
        }
        user.assignRoleToUser(role);
        userDao.save(user);

    }



    @Override
    public User updatePassword(String email, String newPassword) {
        User user = userDao.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User with email: "+ email+ " not found"));
        user.setPassword(passwordEncoder.encode(newPassword));
        return userDao.save(user);
    }
 @Transactional
    @Override
    public User update(User user) {
        // Assurez-vous que l'utilisateur existe avant de mettre à jour
        User existingUser = findById(user.getId());

        // Mettez à jour les champs nécessaires
        if (user.getEmail() != null && !user.getEmail().isEmpty()) {
            existingUser.setEmail(user.getEmail());
        }
        if (user.getFirstName() != null && !user.getFirstName().isEmpty()) {
            existingUser.setFirstName(user.getFirstName());
        }
        if (user.getLastName() != null && !user.getLastName().isEmpty()) {
            existingUser.setLastName(user.getLastName());
        }

        // Mettez à jour les rôles si fournis
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            Set<Role> roles = new HashSet<>();
            for (Role role : user.getRoles()) {
                Optional<Role> existingRole = Optional.ofNullable(roleService.findByName(role.getName()));
                existingRole.ifPresent(roles::add);
            }
            existingUser.setRoles(roles);
        }

        // Sauvegardez les modifications
        return userDao.save(existingUser);
    }



    @Override
    public User updatePasswordBasedOnCurrentPassword(String email, String currentPassword, String newPassword) {
        User foundedUser = userDao.findByEmail(email).orElseThrow(() -> new IllegalArgumentException("User with email: "+ email+ " not found"));
        if (passwordEncoder.matches(currentPassword, foundedUser.getPassword())) {
            foundedUser.setPassword(passwordEncoder.encode(newPassword));
            return userDao.save(foundedUser);
        } else {
            throw new IllegalArgumentException("Current password is incorrect");
        }

    }

    @Override
    public List<User> findUsersByRoles(List<Role> roles) {
        return userDao.findUsersByRoles(roles);
    }

    @Override
    public List<UserDto> getUsersByProjectId(Long projectId) {
        ProjectDto projectDto = projectService.getProjectById(projectId);
        return projectDto.getUsers();
    }
}
