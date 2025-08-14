package com.example.mortgage.users.mapper;

import com.example.mortgage.users.domain.UserEntity;
import com.example.mortgage.users.dto.UserDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Mapper for converting between UserEntity and UserDto.
 */
@Mapper(componentModel = "spring")
public interface UserMapper {
    
    UserDto toDto(UserEntity entity);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "applications", ignore = true)
    @Mapping(target = "decisions", ignore = true)
    UserEntity toEntity(UserDto dto);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "applications", ignore = true)
    @Mapping(target = "decisions", ignore = true)
    void updateEntity(UserDto dto, @MappingTarget UserEntity entity);
}
