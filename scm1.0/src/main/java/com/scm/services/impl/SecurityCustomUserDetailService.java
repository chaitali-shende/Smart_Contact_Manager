package com.scm.services.impl;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.scm.repositories.UserRepository;

import lombok.RequiredArgsConstructor;

// @Service
// public class SecurityCustomUserDetailService implements UserDetailsService {

//     @Autowired
//     private UserRepo userRepo;

//     @Override
//     public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//         // apne user ko load karana hai
//         return userRepo.findByEmail(username)
//                 .orElseThrow(() -> new UsernameNotFoundException("User not found with email : " + username));

//     }
// }
@Service
@RequiredArgsConstructor
public class SecurityCustomUserDetailService implements UserDetailsService {

    private final UserRepository userRepo;

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        com.scm.entities.User user = userRepo.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User
                .builder()
                .username(user.getEmail())
                .password(user.getPassword())
                .authorities(
                        user.getRoleList()
                                .stream()
                                .map(SimpleGrantedAuthority::new)
                                .toList()
                )
                .disabled(!user.isEnabled())
                .build();
    }
}
