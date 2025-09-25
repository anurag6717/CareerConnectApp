package com.careerconnect.security.services;

import com.careerconnect.entities.Role;
import com.careerconnect.entities.User;
import com.careerconnect.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        List<GrantedAuthority> authorities = getUserAuthorities(user);

        return new UserDetailsImpl(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                authorities
        );
    }

    private List<GrantedAuthority> getUserAuthorities(User user) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        //Get user roles
        List<Role> userRoles = user.getUserRoles();
        for (Role role : userRoles) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName().name()));
            //Get each role permissions
            List<SimpleGrantedAuthority> rolePermissions = role.getRolePermissions().stream()
                    .map(eachPermission -> new SimpleGrantedAuthority(eachPermission.getName().name()))
                    .toList();
            authorities.addAll(rolePermissions);
        }
        return authorities;
    }
}
