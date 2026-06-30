package com.smartstore.mapper;

import com.smartstore.dto.response.UserResponse;
import com.smartstore.entity.User;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
    List<UserResponse> toResponseList(List<User> users);
}
