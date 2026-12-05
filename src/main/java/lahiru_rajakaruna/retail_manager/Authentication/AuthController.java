package lahiru_rajakaruna.retail_manager.Authentication;

import lahiru_rajakaruna.retail_manager.Authentication.DTOs.CanIResult;
import lahiru_rajakaruna.retail_manager.Authentication.DTOs.LoginPayloadDTO;
import lahiru_rajakaruna.retail_manager.Authentication.DTOs.LoginResult;
import lahiru_rajakaruna.retail_manager.Authentication.DTOs.LoginSuccessPayload;
import lahiru_rajakaruna.retail_manager.Common.ResponsePayload;
import lahiru_rajakaruna.retail_manager.Common.SessionManager;
import lahiru_rajakaruna.retail_manager.Tenant.DTOs.CreateTenantDTO;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationService authService;
    private final SessionManager sessionManager;

    public AuthController(AuthenticationService authService, RedisSessionManager redisSessionManager) {
        this.authService = authService;
        this.sessionManager = redisSessionManager;
    }

    @GetMapping("/can-i")
    public ResponseEntity<Object> canIAccess(
            @CookieValue(value = SecurityConstants.SESSION_COOKIE_NAME, required = false) String sessionToken,
            @RequestHeader(name = SecurityConstants.CSRF_HEADER) String csrfToken
                                            ) {
        CanIResult result = authService.canI(sessionToken, csrfToken);

        ResponseCookie sessionCookie = ResponseCookie.from(SecurityConstants.SESSION_COOKIE_NAME, result.sessionToken())
                                                     .httpOnly(true)
                                                     .maxAge(SecurityConstants.DEFAULT_SESSION_TTL_24)
                                                     .path("/")
                                                     .secure(true)
                                                     .build();
        return ResponseEntity.ok()
                             .header(HttpHeaders.SET_COOKIE, sessionCookie.toString())
                             .body(result.payload());
    }


    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginSuccessPayload> login(
            @CookieValue(SecurityConstants.SESSION_COOKIE_NAME) String guestSessionToken,
            @RequestBody LoginPayloadDTO loginPayload
                                                    ) {
        LoginResult loginResult = authService.login(loginPayload.getPhoneNumber(), loginPayload.getPassword());
        sessionManager.delete(guestSessionToken);
        ResponseCookie sessionCookie = ResponseCookie.from(SecurityConstants.SESSION_COOKIE_NAME,
                                                           loginResult.sessionToken())
                                                     .path("/")
                                                     .secure(true)
                                                     .httpOnly(true)
                                                     .maxAge(SecurityConstants.DEFAULT_SESSION_TTL_24)
                                                     .sameSite("Lax")
                                                     .build();
        return ResponseEntity.status(HttpStatus.OK)
                             .header(HttpHeaders.SET_COOKIE, sessionCookie.toString())
                             .body(new LoginSuccessPayload("Login Successful", loginResult.csrfToken()));
    }

    @PostMapping(value = "/register", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> register(
            @RequestBody() CreateTenantDTO registerPayload
                                     ) {
        this.authService.register(registerPayload.getPhoneNumber(), registerPayload.getPassword());
        return ResponseEntity.status(HttpStatus.OK)
                             .body(new ResponsePayload("Registration Successful"));
    }
}
