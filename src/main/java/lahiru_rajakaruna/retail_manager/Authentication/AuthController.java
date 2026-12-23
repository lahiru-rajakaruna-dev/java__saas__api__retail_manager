package lahiru_rajakaruna.retail_manager.Authentication;

import lahiru_rajakaruna.retail_manager.Authentication.DTOs.*;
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

    public AuthController(AuthenticationService authService,
                          RedisSessionManager redisSessionManager) {
        this.authService = authService;
        this.sessionManager = redisSessionManager;
    }

    @GetMapping("/can-i")
    public ResponseEntity<CanIResponseDTO> canI(
            @CookieValue(name = SecurityConstants.SESSION_COOKIE_NAME,
                         required = false) String sessionCookie,
            @RequestHeader(name = SecurityConstants.CSRF_HEADER,
                           required = false) String csrfToken) {
        CanIResult result = authService.canI(sessionCookie, csrfToken);

        ResponseEntity<CanIResponseDTO> response = ResponseEntity.ok(result.payload());

        if (result.isGUEST()) {
            ResponseCookie guestSessionCookie = ResponseCookie.from(
                                                                      SecurityConstants.SESSION_COOKIE_NAME,
                                                                      result.sessionToken()
                                                                   )
                                                              .path("/")
                                                              .secure(true)
                                                              .httpOnly(true)
                                                              .maxAge(SecurityConstants.DEFAULT_SESSION_TTL_24)
                                                              .sameSite("Lax")
                                                              .build();
            response.getHeaders()
                    .add(HttpHeaders.SET_COOKIE, guestSessionCookie.toString());
        }
        return response;
    }

    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginSuccessPayload> login(
            @CookieValue(SecurityConstants.SESSION_COOKIE_NAME)
            String guestSessionToken,
            @RequestBody LoginPayloadDTO loginPayload) {
        LoginResult loginResult = authService.login(
                loginPayload.getPhoneNumber(),
                loginPayload.getPassword()
                                                   );
        sessionManager.delete(guestSessionToken);
        ResponseCookie sessionCookie = ResponseCookie.from(
                                                             SecurityConstants.SESSION_COOKIE_NAME,
                                                             loginResult.sessionToken()
                                                          )
                                                     .path("/")
                                                     .secure(true)
                                                     .httpOnly(true)
                                                     .maxAge(SecurityConstants.DEFAULT_SESSION_TTL_24)
                                                     .sameSite("Lax")
                                                     .build();
        return ResponseEntity.status(HttpStatus.OK)
                             .header(
                                     HttpHeaders.SET_COOKIE,
                                     sessionCookie.toString()
                                    )
                             .body(new LoginSuccessPayload(
                                     "Login Successful",
                                     loginResult.csrfToken()
                             ));
    }

    @PostMapping(value = "/register",
                 consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> register(
            @RequestBody() CreateTenantDTO registerPayload) {
        this.authService.register(
                registerPayload.getPhoneNumber(),
                registerPayload.getPassword()
                                 );
        return ResponseEntity.status(HttpStatus.OK)
                             .body(new ResponsePayload("Registration Successful"));
    }
}
