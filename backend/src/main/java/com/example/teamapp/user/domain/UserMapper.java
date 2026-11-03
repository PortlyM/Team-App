package com.example.teamapp.user.domain;

import com.example.teamapp.user.domain.dtos.RegisterUserRequest;
import com.example.teamapp.user.domain.dtos.UserDto;
import com.example.teamapp.user.domain.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;
import org.springframework.data.domain.Page;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface UserMapper {

    @Mapping(target = "password", ignore = true)
    User toEntity(RegisterUserRequest registerUserRequest);

    UserDto toDto(User user);
    List<UserDto> toDtoList(List<User> userList);

    default Page<UserDto> toDto(Page<User> page) {
        if (page == null) {
            return null;
        }
        return page.map(this::toDto);
    }
}
