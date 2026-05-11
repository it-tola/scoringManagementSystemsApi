package com.rupp.tola.dev.scoring_management_system.mapper;

import com.rupp.tola.dev.scoring_management_system.dto.request.PermissionRequest;
import com.rupp.tola.dev.scoring_management_system.dto.response.PermissionResponse;
import com.rupp.tola.dev.scoring_management_system.entity.Permission;
import com.rupp.tola.dev.scoring_management_system.entity.Role;
import org.mapstruct.*;

import java.util.List;
import java.util.Set;
import java.util.UUID;


@Mapper(componentModel = "spring")
public interface PermissionMapper {

    @Mapping(target = "id" , ignore = true)
    @Mapping(target = "createdAt" , ignore = true)
    @Mapping(target = "roles" , ignore = true)
    Permission toEntity(PermissionRequest request);

//    @Mapping(target = "roleIds" , ignore = true)
//    @Mapping(target = "role.name",source = "roleName")
//    PermissionResponse toResponse(Permission permission);

    @Mapping(target = "roleIds",
            expression = "java(getRoleIds(permission.getRoles()))")

    @Mapping(target = "roleNames",
            expression = "java(getRoleNames(permission.getRoles()))")

    PermissionResponse toResponse(Permission permission);
    default List<UUID> getRoleIds(Set<Role> roles) {
        return roles.stream()
                .map(Role::getId)
                .toList();
    }
    default List<String> getRoleNames(Set<Role> roles) {
        return roles.stream()
                .map(Role::getName)
                .toList();
    }

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id" , ignore = true)
    @Mapping(target = "createdAt" , ignore = true)
    @Mapping(target = "roles" , ignore = true)
    void updateFromRequest(@MappingTarget Permission permission, PermissionRequest request);
}
