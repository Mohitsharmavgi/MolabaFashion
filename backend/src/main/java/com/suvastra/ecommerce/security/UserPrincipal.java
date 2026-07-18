package com.suvastra.ecommerce.security;

import com.suvastra.ecommerce.user.Permission;
import com.suvastra.ecommerce.user.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Spring Security adapter around {@link User}. Grants a role authority ("ROLE_ADMIN") plus one
 * fine-grained authority per permission ("PRODUCT_CREATE") so controllers can use either
 * hasRole(...) for coarse checks or hasAuthority(...) for fine-grained ones.
 */
@Getter
public class UserPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final String fullName;
    private final String roleName;
    private final boolean active;
    private final boolean accountNonLocked;
    private final Collection<? extends GrantedAuthority> authorities;

    private UserPrincipal(Long id, String email, String password, String fullName, String roleName,
                           boolean active, boolean accountNonLocked,
                           Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.email = email;
        this.password = password;
        this.fullName = fullName;
        this.roleName = roleName;
        this.active = active;
        this.accountNonLocked = accountNonLocked;
        this.authorities = authorities;
    }

    public static UserPrincipal create(User user) {
        Set<GrantedAuthority> authorities = new HashSet<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName()));
        if (user.getRole().getPermissions() != null) {
            authorities.addAll(user.getRole().getPermissions().stream()
                    .map(Permission::getName)
                    .map(SimpleGrantedAuthority::new)
                    .collect(Collectors.toSet()));
        }

        boolean notLocked = user.getLockedUntil() == null || user.getLockedUntil().isBefore(java.time.LocalDateTime.now());

        return new UserPrincipal(
                user.getId(),
                user.getEmail(),
                user.getPasswordHash(),
                user.getFullName(),
                user.getRole().getName(),
                user.isActive(),
                notLocked,
                authorities);
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
