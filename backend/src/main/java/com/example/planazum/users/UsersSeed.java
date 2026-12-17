package com.example.planazum.users;
import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;


@Component 
@RequiredArgsConstructor 
public class UsersSeed implements ApplicationRunner{

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    @Value("${planazum.admin.password}")
    private String adminPassword;
    
    @Override 
    public void run(ApplicationArguments args){
        if (userRepository.findByUsername("admin").isEmpty()){
            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@example.com");
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            admin.setName("admin");
            admin.setSurname("admin");
            admin.setBirthdate(LocalDate.of(1996, 1, 1));
            userRepository.save(admin);

        }
    }

}
