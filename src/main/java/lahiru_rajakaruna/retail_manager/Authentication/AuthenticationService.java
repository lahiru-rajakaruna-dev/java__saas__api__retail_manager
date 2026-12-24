package lahiru_rajakaruna.retail_manager.Authentication;

import jakarta.transaction.Transactional;
import lahiru_rajakaruna.retail_manager.Authentication.DTOs.AuthSession;
import lahiru_rajakaruna.retail_manager.Authentication.DTOs.CanIResponseDTO;
import lahiru_rajakaruna.retail_manager.Authentication.DTOs.CanIResult;
import lahiru_rajakaruna.retail_manager.Authentication.DTOs.LoginResult;
import lahiru_rajakaruna.retail_manager.Common.SecureTokenGenerator;
import lahiru_rajakaruna.retail_manager.Common.SessionManager;
import lahiru_rajakaruna.retail_manager.Shop.Shop;
import lahiru_rajakaruna.retail_manager.Tenant.DTOs.CreateTenantDTO;
import lahiru_rajakaruna.retail_manager.Tenant.ITenantRepository;
import lahiru_rajakaruna.retail_manager.Tenant.Tenant;
import lahiru_rajakaruna.retail_manager.Tenant.TenantService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;


@Service
public class AuthenticationService {
    private final String DUMMY_HASH;
    private final ITenantRepository tenantRepo;
    private final TenantService tenantService;
    private final PasswordEncoder passwordEncoder;
    private final SessionManager sessionManager;
    private final SecureTokenGenerator secureTokenGenerator;

    public AuthenticationService(
            TenantService tenantService,
            ITenantRepository tenantRepo,
            PasswordEncoder passwordEncoder,
            SessionManager sessionManager,
            SecureTokenGenerator secureTokenGenerator
    ) {
        this.tenantService = tenantService;
        this.tenantRepo = tenantRepo;
        this.passwordEncoder = passwordEncoder;
        this.sessionManager = sessionManager;
        this.secureTokenGenerator = secureTokenGenerator;
        DUMMY_HASH = passwordEncoder.encode("DUMMY_HASH_TO_FIX_TIME_GAP");
    }

    public CanIResult canI(String sessionToken, String csrfToken) {
        String guestSessionToken = secureTokenGenerator.getToken(32);
        String guestCSRFToken = secureTokenGenerator.getToken(32);
        if (isNull(sessionToken)) {
            createGuestSession(guestSessionToken, guestCSRFToken);
            CanIResponseDTO dto = new CanIResponseDTO(
                    CanIResponseStatus.AUTH,
                                                      guestCSRFToken
            );
            return new CanIResult(dto, true, guestSessionToken);
        }
        AuthSession session = sessionManager.get(sessionToken);
        if (isNull(session)) {
            createGuestSession(guestSessionToken, guestCSRFToken);
            CanIResponseDTO dto = new CanIResponseDTO(
                    CanIResponseStatus.AUTH,
                                                      guestCSRFToken
            );
            return new CanIResult(dto, true, guestSessionToken);
        }
        if (isNull(csrfToken)) {
            String lostCSRFToken = session.getCsrfToken();
            CanIResponseDTO dto = new CanIResponseDTO(
                    CanIResponseStatus.CSRF,
                                                      lostCSRFToken
            );
            return new CanIResult(dto, false, null);
        }
        CanIResponseDTO defaultDTO = new CanIResponseDTO(
                CanIResponseStatus.OK,
                                                         null
        );
        return new CanIResult(defaultDTO, false, null);
    }

    private boolean isNull(Object o) {
        return Objects.isNull(o);
    }

    private void createGuestSession(String sessionToken, String csrfToken) {
        AuthSession guestSession = new AuthSession(
                UUID.randomUUID(),
                                                   null,
                                                   null,
                                                   UserRole.GUEST,
                                                   csrfToken
        );
        sessionManager.set(sessionToken, guestSession);
    }

    @Transactional
    public LoginResult login(String phoneNumber, String password) {
        requireNonNull(phoneNumber, "Phone Number Not Provided");
        requireNonNull(password, "Password Not Provided");

        Tenant tenant = tenantRepo.findByPhone(phoneNumber)
                                  .orElse(null);
        /*
         * THIS IS TO MATCH THE TIME WITH NON-REGISTERED PHONE NUMBERS TO REGISTERED PHONE NUMBER
         * HASHING ALGORITHM TAKES TIME TO MATCH. SO IF THERE IS NO TENANT HASHING ALGORITHM HAS NOTHING TO HASH AND
         * COMPARE AGAINST. BY PROVIDING A DUMMY HASH IT ADDS A DUMMY HASHING TIME.
         * */
        String hash = tenant != null ? tenant.getPasswordHash() : DUMMY_HASH;
        boolean passwordMatches = passwordEncoder.matches(password, hash);

        if (tenant == null || !passwordMatches) {
            throw new RuntimeException("Invalid Credentials");
        }

        Shop shop = tenant.getShop();
        String sessionToken = secureTokenGenerator.getToken(32);
        String csrfToken = secureTokenGenerator.getToken(32);
        AuthSession session = new AuthSession(
                tenant.getId(),
                (shop != null) ? shop.getId() : null,
                tenant.getPhoneNumber(),
                UserRole.TENANT,
                csrfToken
        );
        sessionManager.set(sessionToken, session);
        return new LoginResult(csrfToken, sessionToken);
    }

    @Transactional
    public void register(String phoneNumber, String password) {
        requireNonNull(phoneNumber, "Phone number is not provided");
        requireNonNull(password, "Password is not provided");
        requireValidPhoneNumber(phoneNumber);
        requireNonRegisteredPhone(phoneNumber);
        requireStrongPassword(password);

        String passwordHash = passwordEncoder.encode(password);
        tenantService.createTenant(new CreateTenantDTO(
                phoneNumber,
                                                       passwordHash
        ));
    }

    private void requireValidPhoneNumber(String phone) {
        boolean validPhone = Pattern.matches("\\+947[24680] [0-9]{2} [0-9]{2} [0-9]{3}",
                                             phone
        );

        if (!validPhone) {
            throw new IllegalArgumentException("Invalid phone");
        }
    }

    private void requireStrongPassword(String password) {
        boolean hasNumbers = password.matches("(.*\\d.*)+");
        boolean hasSpecialCharacters = password.matches(
                "(.*[!@#$%^&*()\\-_=+\\[\\]{}|;:,.<>/?~].*)");
        boolean hasSimpleCaseLetters = password.matches("(.*[a-z].*)+");
        boolean hasUpperCaseLetters = password.matches("(.*[A-Z].*)");

        if (!hasNumbers ||
            !hasSpecialCharacters ||
            !hasSimpleCaseLetters ||
            !hasUpperCaseLetters) {
            throw new RuntimeException("Weak Password");
        }
    }

    private void requireNonRegisteredPhone(String phoneNumber) {
        Tenant tenant = tenantRepo.findByPhone(phoneNumber)
                                  .orElse(null);

        if (tenant != null) {
            throw new RuntimeException("Require non registered phone number");
        }

    }

    private void requireNonNull(Object o, String message) {
        if (o == null) {
            throw new IllegalArgumentException("Null Parameter: %s".formatted(
                    message));
        }
    }
}
