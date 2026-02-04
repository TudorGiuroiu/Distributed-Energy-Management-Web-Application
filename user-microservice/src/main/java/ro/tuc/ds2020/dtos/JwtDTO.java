package ro.tuc.ds2020.dtos;

import lombok.*;
import ro.tuc.ds2020.entities.ERole;

import java.util.Set;
import java.util.UUID;

@EqualsAndHashCode(callSuper = true)
@RequiredArgsConstructor
@AllArgsConstructor
@Data
public class JwtDTO extends UserDTO {
    private String jwt;

    @Builder(builderMethodName = "JwtDTOBuilder")
    public JwtDTO(UUID id, String name, Set<ERole> roles, String jwt){
        super(id, name, "", roles);
        this.jwt = jwt;
    }
}
