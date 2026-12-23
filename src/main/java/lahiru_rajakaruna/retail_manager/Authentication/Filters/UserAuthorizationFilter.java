package lahiru_rajakaruna.retail_manager.Authentication.Filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lahiru_rajakaruna.retail_manager.Authentication.DTOs.AuthSession;
import lahiru_rajakaruna.retail_manager.Authentication.PrincipalRoleGrantedAuthorities;
import lahiru_rajakaruna.retail_manager.Authentication.SecurityConstants;
import lahiru_rajakaruna.retail_manager.Authentication.UserAuthenticationToken;
import lahiru_rajakaruna.retail_manager.Authentication.UserCredentials;
import lahiru_rajakaruna.retail_manager.Common.SessionManager;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collection;


public class UserAuthorizationFilter extends OncePerRequestFilter {
    private final SessionManager sessionManager;

    public UserAuthorizationFilter(SessionManager sessionManager) {
        this.sessionManager = sessionManager;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
    throws ServletException, IOException {
        String sessionToken = getSessionToken(request);
        AuthSession session = sessionToken == null ? null : sessionManager.get(
                sessionToken);
        String csrfToken = getCSRFToken(request);

        if (!isNull(session) && !isNull(csrfToken)) {
            if (csrfTokenMatched(session.getCsrfToken(), csrfToken)) {
                authenticate(
                        session.getUserId()
                               .toString(),
                        getCredentials(session),
                        getAuthorities(session)
                            );
            }
        }
        filterChain.doFilter(request, response);
    }

    private Collection<GrantedAuthority> getAuthorities(AuthSession session) {
        return PrincipalRoleGrantedAuthorities.get(session.getRole());
    }

    private UserCredentials getCredentials(AuthSession session) {
        return new UserCredentials(session.getPhone(), session.getCsrfToken());
    }

    /**
     * Creates empty security context, places a UserAuthenticationToken inside
     * security context and set the context in the security context holder.
     *
     * @param principal          Authenticating user's id
     * @param credentials        UserCredentials instance containing
     *                           authenticating
     *                           user's credentials
     * @param grantedAuthorities Collection containing
     *                           authenticating user's authorities
     */
    private void authenticate(String principal,
                              UserCredentials credentials,
                              Collection<GrantedAuthority> grantedAuthorities) {
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        UserAuthenticationToken authentication = new UserAuthenticationToken(principal,
                                                                             credentials,
                                                                             grantedAuthorities
        );
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
    }

    /**
     * CSRF is a random secure bytes converted to a string, this function
     * compares individual bytes
     *
     * @param sessionCSRF token saved within session
     * @param requestCSRF token extracted from the request
     */
    private boolean csrfTokenMatched(String sessionCSRF, String requestCSRF) {
        return MessageDigest.isEqual(
                sessionCSRF.getBytes(StandardCharsets.UTF_8),
                requestCSRF.getBytes(StandardCharsets.UTF_8)
                                    );
    }

    private boolean isNull(Object object) {
        return object == null;
    }

    private String getSessionToken(HttpServletRequest request) {
        Cookie sessionCookie = null;
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }
        for (Cookie cookie : cookies) {
            if (cookie.getName()
                      .equals(SecurityConstants.SESSION_COOKIE_NAME)) {
                sessionCookie = cookie;
                break;
            }
        }
        if (sessionCookie == null) {
            return null;
        }
        return sessionCookie.getValue();
    }

    private String getCSRFToken(HttpServletRequest request) {
        return request.getHeader(SecurityConstants.CSRF_HEADER);
    }
}
