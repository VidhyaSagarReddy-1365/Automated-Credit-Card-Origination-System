package com.creditcard.origination.DTO;

import com.creditcard.origination.enums.CardTier;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CardResponse {

    private Long cardId;
    private CardTier cardTier;
    private BigDecimal creditLimit;
    private LocalDate expiryDate;
    private boolean active;
}
