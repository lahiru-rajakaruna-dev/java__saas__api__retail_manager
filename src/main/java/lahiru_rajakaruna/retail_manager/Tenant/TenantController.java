package lahiru_rajakaruna.retail_manager.Tenant;

import com.sun.jdi.request.InvalidRequestStateException;
import lahiru_rajakaruna.retail_manager.Authentication.DTOs.AuthSession;
import lahiru_rajakaruna.retail_manager.Authentication.SecurityConstants;
import lahiru_rajakaruna.retail_manager.Common.SessionManager;
import lahiru_rajakaruna.retail_manager.Tenant.DTOs.CreateTenantDTO;
import lahiru_rajakaruna.retail_manager.Tenant.DTOs.PatchDTO;
import lahiru_rajakaruna.retail_manager.Tenant.DTOs.ResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tenants")
public class TenantController {

    private final TenantService tenantService;
    private final SessionManager sessionManager;

    public TenantController(
            TenantService tenantService, SessionManager sessionManager) {
        this.tenantService = tenantService;
        this.sessionManager = sessionManager;
    }

    @GetMapping()
    public ResponseEntity<ResponseDTO> getTenantDetails(
            @CookieValue(required = true, name = SecurityConstants.SESSION_COOKIE_NAME) String sessionToken
                                                       ) {
        AuthSession session = sessionManager.get(sessionToken);
        if (session == null) {
            throw new InvalidRequestStateException("Invalid request");
        }
        ResponseDTO user = this.tenantService.getTenantById(session.getUserId());
        return ResponseEntity.status(HttpStatus.OK)
                             .body(user);
    }

    @PatchMapping()
    public ResponseEntity<ResponseDTO> patchTenant(
            @RequestBody PatchDTO updates,
            @CookieValue(name = SecurityConstants.SESSION_COOKIE_NAME) String sessionToken
                                                  ) {
        AuthSession session = sessionManager.get(sessionToken);
        if (session == null) {
            throw new InvalidRequestStateException("Invalid request");
        }
        ResponseDTO updatedTenant = tenantService.patchProfileById(session.getUserId(),
                                                                   updates);
        return ResponseEntity.status(HttpStatus.PARTIAL_CONTENT)
                             .body(updatedTenant);
    }

    @PostMapping
    public ResponseEntity<ResponseDTO> createTenant(
            @RequestBody CreateTenantDTO tenantData
                                                   ) {
        ResponseDTO tenant = tenantService.createTenant(tenantData);
        return ResponseEntity.status(HttpStatus.CREATED)
                             .body(tenant);
    }

}
