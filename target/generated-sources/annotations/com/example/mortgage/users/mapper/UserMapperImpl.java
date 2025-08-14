package com.example.mortgage.users.mapper;

import com.example.mortgage.users.domain.UserEntity;
import com.example.mortgage.users.dto.UserDto;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-08-14T03:44:14+0300",
    comments = "version: 1.5.5.Final, compiler: Eclipse JDT (IDE) 3.42.50.v20250729-0351, environment: Java 21.0.8 (Eclipse Adoptium)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserDto toDto(UserEntity entity) {
        if ( entity == null ) {
            return null;
        }

        UserDto userDto = new UserDto();

        userDto.id = entity.getId();
        userDto.username = entity.getUsername();
        userDto.email = entity.getEmail();
        userDto.nationalId = entity.getNationalId();
        userDto.firstName = entity.getFirstName();
        userDto.lastName = entity.getLastName();
        userDto.phoneNumber = entity.getPhoneNumber();
        userDto.role = entity.getRole();
        userDto.isActive = entity.getIsActive();
        userDto.createdAt = entity.getCreatedAt();
        userDto.updatedAt = entity.getUpdatedAt();

        return userDto;
    }

    @Override
    public UserEntity toEntity(UserDto dto) {
        if ( dto == null ) {
            return null;
        }

        UserEntity.UserEntityBuilder userEntity = UserEntity.builder();

        userEntity.email( dto.email );
        userEntity.firstName( dto.firstName );
        userEntity.isActive( dto.isActive );
        userEntity.lastName( dto.lastName );
        userEntity.nationalId( dto.nationalId );
        userEntity.phoneNumber( dto.phoneNumber );
        userEntity.role( dto.role );
        userEntity.username( dto.username );

        return userEntity.build();
    }

    @Override
    public void updateEntity(UserDto dto, UserEntity entity) {
        if ( dto == null ) {
            return;
        }

        entity.setEmail( dto.email );
        entity.setFirstName( dto.firstName );
        entity.setIsActive( dto.isActive );
        entity.setLastName( dto.lastName );
        entity.setNationalId( dto.nationalId );
        entity.setPhoneNumber( dto.phoneNumber );
        entity.setRole( dto.role );
        entity.setUsername( dto.username );
    }
}
