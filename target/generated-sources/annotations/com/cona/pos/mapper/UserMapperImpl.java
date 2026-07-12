package com.cona.pos.mapper;

import com.cona.pos.dto.response.UserSummaryResponse;
import com.cona.pos.entity.User;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-07-12T21:25:01+0700",
    comments = "version: 1.6.2, compiler: javac, environment: Java 21.0.11 (Microsoft)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserSummaryResponse toSummaryResponse(User user) {
        if ( user == null ) {
            return null;
        }

        String username = null;
        String name = null;
        String role = null;

        username = user.getUsername();
        name = user.getName();
        role = user.getRole();

        UserSummaryResponse userSummaryResponse = new UserSummaryResponse( username, name, role );

        return userSummaryResponse;
    }
}
