package lahiru_rajakaruna.retail_manager.Authentication.DTOs;

public record CanIResult(CanIResponseDTO payload, boolean isGUEST, String sessionToken) {
}
