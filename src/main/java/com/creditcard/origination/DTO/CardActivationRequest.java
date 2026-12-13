package com.creditcard.origination.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardActivationRequest {

    @NotBlank(message = "PIN is required")
    @Pattern(
        regexp = "[0-9]{4}",
        message = "PIN must contain exactly 4 digits"
    )
    private String pin;
}
