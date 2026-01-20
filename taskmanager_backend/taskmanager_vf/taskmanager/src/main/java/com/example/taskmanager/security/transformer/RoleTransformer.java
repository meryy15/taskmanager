package com.example.taskmanager.security.transformer;

import com.example.taskmanager.security.bean.Role;
import com.example.taskmanager.security.dto.RoleDto;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class RoleTransformer  {


    public Role toEntity(RoleDto dto) {
        if (dto == null) {
            return null;
        } else {
            Role role = new Role();
            role.setRoleId(dto.getRoleId());
            role.setName(dto.getName());
            return role;
        }
    }

    public RoleDto toDto(Role entity) {
        if (entity == null) {
            return null;
        } else {
            RoleDto roleDto = new RoleDto();
            roleDto.setRoleId(entity.getRoleId());
            roleDto.setName(entity.getName());
            return roleDto;
        }
    }

    public List<RoleDto> toDto(List<Role> roleList){
        if (roleList.isEmpty()){
            return Collections.emptyList();
        }
        return roleList.stream()
                .map(this::toDto)
                .toList();
    }

    public List<Role> toEntity(List<RoleDto> roleDtoList){
        if (roleDtoList.isEmpty()){
            return Collections.emptyList();
        }
        return roleDtoList.stream()
                .map(this::toEntity)
                .toList();
    }
}
