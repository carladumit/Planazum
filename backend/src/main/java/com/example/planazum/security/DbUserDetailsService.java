package com.example.planazum.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import com.example.planazum.users.UserRepository;
import com.example.planazum.users.User;

@Service
@RequiredArgsConstructor
public class DbUserDetailsService implements UserDetailsService {

        private final UserRepository userRepository;

         @Override
        public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

            return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                    .password(user.getPassword())
                    .roles(user.getRole().name())
                    //if the user is not active then reject the connection
                    .disabled(!user.isEnabled())
                    .build();
        }


}
