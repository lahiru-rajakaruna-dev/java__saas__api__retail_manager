package lahiru_rajakaruna.retail_manager.AuthTests;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import lahiru_rajakaruna.retail_manager.Authentication.DTOs.AuthSession;
import lahiru_rajakaruna.retail_manager.Authentication.DefaultSecureTokenGenerator;
import lahiru_rajakaruna.retail_manager.Authentication.Filters.UserAuthorizationFilter;
import lahiru_rajakaruna.retail_manager.Authentication.SecurityConstants;
import lahiru_rajakaruna.retail_manager.Authentication.UserRole;
import lahiru_rajakaruna.retail_manager.Common.SecureTokenGenerator;
import lahiru_rajakaruna.retail_manager.Common.SessionManager;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
public class TestUserAuthenticationFilter {
    @Mock
    SessionManager sessionManager;
    @InjectMocks
    UserAuthorizationFilter authFilter;
    SecureTokenGenerator secureTokenGenerator;

    MockHttpServletRequest mockRequest = new MockHttpServletRequest();
    MockHttpServletResponse mockResponse = new MockHttpServletResponse();
    MockFilterChain mockFilterChain = new MockFilterChain();

    public TestUserAuthenticationFilter() {
        this.secureTokenGenerator = new DefaultSecureTokenGenerator();
    }

    private AuthSession getAuthSession(String csrf) {
        return new AuthSession(UUID.randomUUID(),
                               null,
                               "0718574888",
                               UserRole.TENANT,
                               csrf);
    }

    @BeforeEach
    public void reset() {
        mockRequest.clearAttributes();
        SecurityContextHolder.clearContext();
    }

    @Test
    public void shouldNotAuthenticateWhenThereIsNoSessionTokenAndNoCSRFToken() {
        try {
            authFilter.doFilter(mockRequest, mockResponse, mockFilterChain);
            SecurityContext sc = SecurityContextHolder.getContext();
            Assertions.assertThat(sc)
                      .isNotNull();
            Assertions.assertThat(sc.getAuthentication())
                      .isNull();
        } catch (ServletException | IOException e) {
            System.out.println(e.getMessage());
        }
    }

    @Test
    public void shouldNotAuthenticateWhenSessionTokenIsNull() {
        String CSRF_TOKEN = secureTokenGenerator.getToken(32);
        mockRequest.addHeader(SecurityConstants.CSRF_HEADER, CSRF_TOKEN);
        try {
            authFilter.doFilter(mockRequest, mockResponse, mockFilterChain);
            SecurityContext sc = SecurityContextHolder.getContext();
            Assertions.assertThat(sc)
                      .isNotNull();
            Assertions.assertThat(sc.getAuthentication())
                      .isNull();
        } catch (ServletException | IOException e) {
            System.out.println(e.getMessage());
        }
    }

    @Test
    public void shouldNotAuthenticateWhenCSRFTokenIsNull() {
        String SESSION_COOKIE = secureTokenGenerator.getToken(32);
        String CSRF_TOKEN = secureTokenGenerator.getToken(32);
        Cookie sessionCookie = new Cookie(SecurityConstants.SESSION_COOKIE_NAME,
                                          SESSION_COOKIE);
        mockRequest.setCookies(sessionCookie);
        Mockito.when(sessionManager.get(Mockito.eq(SESSION_COOKIE)))
               .thenReturn(getAuthSession(CSRF_TOKEN));
        try {
            authFilter.doFilter(mockRequest, mockResponse, mockFilterChain);
            SecurityContext sc = SecurityContextHolder.getContext();
            Assertions.assertThat(sc)
                      .isNotNull();
            Assertions.assertThat(sc.getAuthentication())
                      .isNull();
        } catch (ServletException | IOException e) {
            System.out.println(e.getMessage());
        }
    }

    @Test
    public void shouldNotAuthenticateWhenSessionTokenIsInvalid() {
        String SESSION_COOKIE = secureTokenGenerator.getToken(32);
        Cookie sessionCookie = new Cookie(SecurityConstants.SESSION_COOKIE_NAME,
                                          SESSION_COOKIE);
        mockRequest.setCookies(sessionCookie);
        Mockito.when(sessionManager.get(Mockito.any()))
               .thenReturn(null);
        try {
            authFilter.doFilter(mockRequest, mockResponse, mockFilterChain);
            SecurityContext sc = SecurityContextHolder.getContext();
            Assertions.assertThat(sc)
                      .isNotNull();
            Assertions.assertThat(sc.getAuthentication())
                      .isNull();
        } catch (ServletException | IOException e) {
            System.out.println(e.getMessage());
        }
    }

    @Test
    public void shouldNotAuthenticateWhenCSRFMissMatch() {
        String CSRF_TOKEN = secureTokenGenerator.getToken(32);
        String SESSION_TOKEN = secureTokenGenerator.getToken(32);
        Cookie sessionCookie = new Cookie(SecurityConstants.SESSION_COOKIE_NAME,
                                          SESSION_TOKEN);
        mockRequest.setCookies(sessionCookie);
        Mockito.when(sessionManager.get(Mockito.eq(SESSION_TOKEN)))
               .thenReturn(getAuthSession("this-is-csrf"));

        try {
            authFilter.doFilter(mockRequest, mockResponse, mockFilterChain);
            SecurityContext sc = SecurityContextHolder.getContext();
            Assertions.assertThat(sc)
                      .isNotNull();
            Assertions.assertThat(sc.getAuthentication())
                      .isNull();
        } catch (ServletException | IOException e) {
            System.out.println(e);
        }
    }

    @Test
    public void shouldAuthenticateWhenValidSessionAndCSRFMatch() {
        String CSRF_TOKEN = secureTokenGenerator.getToken(32);
        String SESSION_TOKEN = secureTokenGenerator.getToken(32);
        Cookie sessionCookie = new Cookie(SecurityConstants.SESSION_COOKIE_NAME,
                                          SESSION_TOKEN);
        mockRequest.setCookies(sessionCookie);
        mockRequest.addHeader(SecurityConstants.CSRF_HEADER, CSRF_TOKEN);
        Mockito.when(sessionManager.get(Mockito.eq(SESSION_TOKEN)))
               .thenReturn(getAuthSession(CSRF_TOKEN));

        try {
            authFilter.doFilter(mockRequest, mockResponse, mockFilterChain);
            SecurityContext sc = SecurityContextHolder.getContext();
            Assertions.assertThat(sc)
                      .isNotNull();
            Assertions.assertThat(sc.getAuthentication())
                      .isNotNull();
        } catch (ServletException | IOException e) {
            System.out.println(e);
        }
    }
}
