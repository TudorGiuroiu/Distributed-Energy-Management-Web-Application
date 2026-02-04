package ro.tuc.ds2020.controllers;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import ro.tuc.ds2020.dtos.LoginRequestDTO;
import ro.tuc.ds2020.dtos.JwtDTO;
import ro.tuc.ds2020.entities.ERole;
import ro.tuc.ds2020.security.JwtUtils;
import ro.tuc.ds2020.security.MyUserDetails;
import ro.tuc.ds2020.services.AuthenticationService;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping(value = "/auth")
@AllArgsConstructor
@CrossOrigin
public class AuthController {

    private final AuthenticationService authenticationService;
    private final JwtUtils jwtUtils;

    @PostMapping(value = "/login")
    public ResponseEntity<JwtDTO> authenticateUser(@Valid @RequestBody LoginRequestDTO loginRequestDTO){
        Authentication authentication = authenticationService.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequestDTO.getUsername(), loginRequestDTO.getPassword())
        );

        SecurityContextHolder.getContext().setAuthentication(authentication);
        String jwt = jwtUtils.generateJwtToken(authentication);

        MyUserDetails userDetails = (MyUserDetails) authentication.getPrincipal();
        Set<ERole> roles = userDetails.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .map(ERole::valueOf)
                .collect(Collectors.toSet());

        return ResponseEntity.ok(
                JwtDTO.JwtDTOBuilder()
                        .jwt(jwt)
                        .id(userDetails.getId())
                        .name(userDetails.getUsername())
                        .roles(roles)
                        .build()
        );
    }
}
