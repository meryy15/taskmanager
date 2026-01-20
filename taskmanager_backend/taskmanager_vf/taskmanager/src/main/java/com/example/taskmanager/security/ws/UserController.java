package com.example.taskmanager.security.ws;

import com.example.taskmanager.security.bean.Role;
import com.example.taskmanager.security.bean.User;
import com.example.taskmanager.security.dto.UserDto;
import com.example.taskmanager.security.service.facade.UserService;
import com.example.taskmanager.security.transformer.UserTransformer;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;
    @Autowired
    private UserTransformer userTransformer;

    @GetMapping("/")
    public ResponseEntity<List<UserDto>> findAll() {
        List<UserDto> userDtos = userTransformer.toDto(userService.findAll());
        return ResponseEntity.ok(userDtos);
    }

    @PostMapping("/create")
    public ResponseEntity<UserDto> createUser(@RequestBody UserDto userDto) {
        UserDto createdUser = userService.createUser(userDto);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }


    @PostMapping("/{email}/assign-role")
    public ResponseEntity<Void> assignRoleToUser(@PathVariable String email, @RequestParam String roleName) {
        try {
            userService.assignRoleToUser(email, roleName);
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().build();
        }
    }


    @PostMapping("/")
    public ResponseEntity<UserDto> save(@RequestBody UserDto userDto) throws MessagingException {
        User user = userTransformer.toEntity(userDto);
        //user = userService.saveWithAssociatedEmployee(user);
        return new ResponseEntity<>(userTransformer.toDto(user), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDto> update(@PathVariable Long id, @RequestBody UserDto userDto) {

        User user = userTransformer.toEntity(userDto);
        user.setId(id);


        User updatedUser = userService.update(user);


        return new ResponseEntity<>(userTransformer.toDto(updatedUser), HttpStatus.OK);
    }


    @PatchMapping("/update-password/email/{email}/new-password/{newPassword}")
    public ResponseEntity<UserDto> updatePassword(@PathVariable String email, @PathVariable String newPassword) {
        User user = userService.updatePassword(email, newPassword);
        return new ResponseEntity<>(userTransformer.toDto(user), HttpStatus.ACCEPTED);
    }

    @PatchMapping("/update-password/email/{email}/current-password/{currentPassword}/new-password/{newPassword}")
    public ResponseEntity<UserDto> updatePasswordBasedOnCurrentPassword(@PathVariable String email, @PathVariable String currentPassword, @PathVariable String newPassword) {
        User user = userService.updatePasswordBasedOnCurrentPassword(email, currentPassword, newPassword);
        return new ResponseEntity<>(userTransformer.toDto(user), HttpStatus.ACCEPTED);
    }

    @DeleteMapping("/id/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        userService.delete(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }


    @GetMapping("/id/{id}")
    public ResponseEntity<UserDto> findById(@PathVariable Long id) {
        UserDto userDto = userTransformer.toDto(userService.findById(id));
        return ResponseEntity.ok(userDto);
    }

    @PostMapping("/by-roles")
    public List<User> findUsersByRoles(@RequestBody List<Role> roles) {
        return userService.findUsersByRoles(roles);
    }

    @GetMapping("/get-me")
    public UserDto getMe(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Object principal = authentication.getPrincipal();
        UserDto userDto = null;
        if (principal != null){
            User user = userService.loadUserByEmail(principal.toString());
            userDto = userTransformer.toDto(user);
        }
        return userDto;
    }

    @GetMapping("/projectId/{projectId}")
    public List<UserDto> getUsersByProjectId(@PathVariable  Long projectId){
        return userService.getUsersByProjectId(projectId);
    }
}
