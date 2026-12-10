package co.appointment.mapper;

import co.appointment.payload.requests.RegisterUserRequest;
import co.appointment.web.dto.UserRepresentationDto;
import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;
import org.springframework.util.StringUtils;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserMapper {

    @Mapping(target = "credentials", source = "password", qualifiedByName = "mapToPasswordCredentials")
    UserRepresentationDto mapToDto(RegisterUserRequest request);

    @Named("mapToPasswordCredentials")
    default List<UserRepresentationDto.CredentialsRepresentationDto> mapPasswordCredentials(String password) {
        if (!StringUtils.hasText(password)) {
            return List.of();
        }

        return List.of(UserRepresentationDto.CredentialsRepresentationDto.builder()
                .value(password)
                .build());
    }
}
