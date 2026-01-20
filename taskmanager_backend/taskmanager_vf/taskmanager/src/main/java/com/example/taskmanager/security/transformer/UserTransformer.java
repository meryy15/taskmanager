package com.example.taskmanager.security.transformer;

import com.example.taskmanager.security.bean.User;
import com.example.taskmanager.security.dto.UserDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

@Component
public class UserTransformer  {

    @Autowired
    private RoleTransformer roleTransformer;

    public User toEntity(UserDto dto) {
        if (dto == null) {
            return null;
        } else {
            User user = new User();
            user.setId(dto.getId());
            user.setFirstName(dto.getFirstName());
            user.setLastName(dto.getLastName());
            user.setEmail(dto.getEmail());
            user.setPassword(dto.getPassword());
            user.setEnabled(dto.isEnabled());
            user.setRoles(new HashSet<>(roleTransformer.toEntity(dto.getRoleDtos())));
            return user;
        }
    }

    public UserDto toDto(User entity) {
        if (entity == null) {
            return null;
        } else {
            UserDto userDto = new UserDto();
            userDto.setId(entity.getId());
            userDto.setFirstName(entity.getFirstName());
            userDto.setLastName(entity.getLastName());
            userDto.setEmail(entity.getEmail());
            userDto.setEnabled(entity.isEnabled());
            userDto.setRoleDtos(new ArrayList<>(roleTransformer.toDto(entity.getRoles().stream().toList())));
            return userDto;
        }
    }

    public List<UserDto> toDto(List<User> userList){
        if (userList.isEmpty()){
            return Collections.emptyList();
        }
        return userList.stream()
                .map(this::toDto)
                .toList();
    }

    public List<User> toEntity(List<UserDto> userDtoList){
        if (userDtoList.isEmpty()){
            return Collections.emptyList();
        }
        return userDtoList.stream()
                .map(this::toEntity)
                .toList();
    }
}
