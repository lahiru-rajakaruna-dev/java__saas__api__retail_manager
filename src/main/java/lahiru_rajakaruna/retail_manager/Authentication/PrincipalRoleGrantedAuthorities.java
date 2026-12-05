package lahiru_rajakaruna.retail_manager.Authentication;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;

public class PrincipalRoleGrantedAuthorities {

    private PrincipalRoleGrantedAuthorities() {
    }

    public static List<GrantedAuthority> get(UserRole role) {
        switch (role) {
            case ADMIN -> {
                return List.of(new SimpleGrantedAuthority("ROLE_" + "ADMIN"));
            }
            case GUEST -> {
                return List.of(new SimpleGrantedAuthority("ROLE_" + "GUEST"));
            }
            case TENANT -> {
                return List.of(new SimpleGrantedAuthority("ROLE_" + "TENANT"));
            }
            default -> {
                return List.of();
            }
        }
    }
}
