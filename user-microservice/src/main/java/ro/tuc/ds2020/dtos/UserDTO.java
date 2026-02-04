package ro.tuc.ds2020.dtos;

import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.hateoas.RepresentationModel;
import ro.tuc.ds2020.entities.ERole;
import ro.tuc.ds2020.entities.Role;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class UserDTO extends RepresentationModel<UserDTO> {
    private UUID id;
    private String name;
    private String password;
    private Set<ERole> roles;
}
