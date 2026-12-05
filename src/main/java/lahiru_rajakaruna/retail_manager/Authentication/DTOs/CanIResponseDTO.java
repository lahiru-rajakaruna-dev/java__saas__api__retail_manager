package lahiru_rajakaruna.retail_manager.Authentication.DTOs;

import lahiru_rajakaruna.retail_manager.Authentication.CanIResponseStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class CanIResponseDTO {
    public CanIResponseStatus status;
    public String payload;
}
