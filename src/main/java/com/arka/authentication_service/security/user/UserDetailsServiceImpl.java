package com.arka.authentication_service.security.user;

import com.arka.authentication_service.model.Permission;
import com.arka.authentication_service.model.Role;
import com.arka.authentication_service.model.User;
import com.arka.authentication_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Attempting authentication for user with email: {}", username);
        User user = getUserByEmail(username);
        Set<SimpleGrantedAuthority> authorities = getAuthorities(user.getRoles());

        return createUserDetails(user, authorities);
    }

    public User getUserByEmail(String email){
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> {
                    log.warn("User not found: {}", email);
                    return new UsernameNotFoundException("User not found: " + email);
                });
    }

    public Set<SimpleGrantedAuthority> getAuthorities(Set<Role> roles) {
        if (roles == null || roles.isEmpty()) {
            log.debug("User does not have any roles assigned.");
            return Collections.emptySet();
        }

        Set<SimpleGrantedAuthority> authorities = new HashSet<>();

        for (Role role : roles) {
            if (role == null || role.getName() == null) continue;

            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName()));

            if (role.getPermissions() != null) {
                for (Permission permission : role.getPermissions()) {
                    if (permission != null && permission.getName() != null) {
                        authorities.add(new SimpleGrantedAuthority(permission.getName().toString()));
                    }
                }
            }
        }

        return authorities;
    }

    private UserDetailsImpl createUserDetails(User user, Set<SimpleGrantedAuthority> authorities){
        return new UserDetailsImpl(
                user.getEmail(),
                user.getPassword(),
                user.isEnabled(),
                user.isAccountNonExpired(),
                user.isCredentialsNonExpired(),
                user.isAccountNonLocked(),
                authorities
        );
    }
}
