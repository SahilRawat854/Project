package com.bikerental.security;

import com.bikerental.model.User;
import com.bikerental.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * Custom UserDetailsService implementation for Spring Security.
 * Loads user details from the database and creates Spring Security UserDetails objects.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public UserDetails loadUserByUsername(String usernameOrEmail) throws UsernameNotFoundException {
        // Find user by email or phone
        User user = userRepository.findByEmailOrPhone(usernameOrEmail)
                .orElseThrow(() -> 
                    new UsernameNotFoundException("User not found with email or phone: " + usernameOrEmail));

        return UserPrincipal.create(user);
    }

    @Transactional
    public UserDetails loadUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> 
                    new UsernameNotFoundException("User not found with id: " + id));

        return UserPrincipal.create(user);
    }

    /**
     * UserPrincipal implementation for Spring Security
     */
    public static class UserPrincipal implements UserDetails {
        private Long id;
        private String email;
        private String phone;
        private String password;
        private List<GrantedAuthority> authorities;
        private boolean enabled;
        private boolean accountNonExpired;
        private boolean accountNonLocked;
        private boolean credentialsNonExpired;

        public UserPrincipal(Long id, String email, String phone, String password, 
                           List<GrantedAuthority> authorities, boolean enabled, 
                           boolean accountNonExpired, boolean accountNonLocked, 
                           boolean credentialsNonExpired) {
            this.id = id;
            this.email = email;
            this.phone = phone;
            this.password = password;
            this.authorities = authorities;
            this.enabled = enabled;
            this.accountNonExpired = accountNonExpired;
            this.accountNonLocked = accountNonLocked;
            this.credentialsNonExpired = credentialsNonExpired;
        }

        public static UserPrincipal create(User user) {
            List<GrantedAuthority> authorities = Collections.singletonList(
                new SimpleGrantedAuthority(user.getRole().name())
            );

            boolean accountNonLocked = !user.isAccountLocked();
            boolean enabled = user.getIsActive();

            return new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getPhone(),
                user.getPasswordHash(),
                authorities,
                enabled,
                true, // accountNonExpired - we don't have account expiry
                accountNonLocked,
                true  // credentialsNonExpired - we don't have password expiry
            );
        }

        public Long getId() {
            return id;
        }

        public String getEmail() {
            return email;
        }

        public String getPhone() {
            return phone;
        }

        @Override
        public String getUsername() {
            return email; // Use email as username
        }

        @Override
        public String getPassword() {
            return password;
        }

        @Override
        public List<GrantedAuthority> getAuthorities() {
            return authorities;
        }

        @Override
        public boolean isAccountNonExpired() {
            return accountNonExpired;
        }

        @Override
        public boolean isAccountNonLocked() {
            return accountNonLocked;
        }

        @Override
        public boolean isCredentialsNonExpired() {
            return credentialsNonExpired;
        }

        @Override
        public boolean isEnabled() {
            return enabled;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            UserPrincipal that = (UserPrincipal) o;
            return id.equals(that.id);
        }

        @Override
        public int hashCode() {
            return id.hashCode();
        }
    }
}
