package com.cona.pos.mapper;

import com.cona.pos.dto.response.UserSummaryResponse;
import com.cona.pos.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserSummaryResponse toSummaryResponse(User user);
}