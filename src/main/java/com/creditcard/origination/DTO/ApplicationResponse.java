package com.creditcard.origination.DTO;

import com.creditcard.origination.enums.ApplicationStatus;
import com.creditcard.origination.enums.CardTier;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApplicationResponse {

    private Long applicationId;

    private ApplicationStatus status;

    private Long cardId;

    private CardTier cardTier;

    private BigDecimal creditLimit;

    private String rejectionReason;
}
