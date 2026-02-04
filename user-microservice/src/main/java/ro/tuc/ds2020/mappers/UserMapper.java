package ro.tuc.ds2020.mappers;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import ro.tuc.ds2020.dtos.UserDTO;
import ro.tuc.ds2020.entities.ERole;
import ro.tuc.ds2020.entities.Role;
import ro.tuc.ds2020.entities.User;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {
    @Mapping(source = "roles", target = "roles", qualifiedByName = "setOfRolesToSetOfERoles")
    UserDTO userToUserDTO(User user);

    @Named("setOfRolesToSetOfERoles")
    default Set<ERole> setOfRolesToSetOfERoles(Set<Role> roles){
        return roles.stream()
                .map(Role::getName)
                .collect(Collectors.toSet());
    }
}
