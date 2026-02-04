package ro.tuc.ds2020.configurations;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import ro.tuc.ds2020.entities.ERole;
import ro.tuc.ds2020.entities.Role;
import ro.tuc.ds2020.entities.User;
import ro.tuc.ds2020.repositories.RoleRepository;
import ro.tuc.ds2020.repositories.UserRepository;
import ro.tuc.ds2020.services.RabbitMqProducerService;

import java.util.List;
import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class Bootstrap {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    @Autowired
    private final PasswordEncoder passwordEncoder;
    private final RabbitMqProducerService producer;
    private static final Logger LOGGER = LoggerFactory.getLogger(Bootstrap.class);
    @EventListener(ApplicationReadyEvent.class)
    public void bootstrapData(){

        try {
            bootstrapRoleData();
            bootstrapUserData();
            LOGGER.info("Bootstrap finished.");
        }
        catch (Exception e){
            LOGGER.info("Bootstrap already executed. Skipping bootstrap.");
        }
    }

    private void bootstrapRoleData() {
        for (ERole eRole : ERole.values()) {
            if (roleRepository.findByName(eRole).isEmpty()) {
                roleRepository.save(
                        Role.builder().name(eRole).build()
                );
            }
        }
    }

    private void bootstrapUserData() {
        Set<Role> roles1 = roleRepository.findByNameIsIn(Set.of(ERole.ADMINISTRATOR, ERole.CLIENT));
        Set<Role> roles2 = roleRepository.findByNameIsIn(Set.of(ERole.CLIENT));

        User user1 = userRepository.save(
                User.builder()
                        .name("tudor")
                        .password(passwordEncoder.encode("password"))
                        .roles(roles1)
                        .build()
        );
        User user2 = userRepository.save(
                User.builder()
                        .name("horea")
                        .password(passwordEncoder.encode("password"))
                        .roles(roles2)
                        .build()
        );

        producer.sendInsertMessage(user1.getId());
        producer.sendInsertMessage(user2.getId());
    }
}
