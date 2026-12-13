
package com.creditcard.origination.service;

import com.creditcard.origination.DTO.CardActivationRequest;
import com.creditcard.origination.DTO.CardActivationResponse;
import com.creditcard.origination.DTO.CardResponse;
import com.creditcard.origination.entity.VirtualCard;
import com.creditcard.origination.repository.VirtualCardRepository;
import com.creditcard.origination.exception.CardNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VirtualCardService {

    @Autowired
    private VirtualCardRepository virtualCardRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Transactional
    public CardActivationResponse activateCard(
            Long cardId,
            CardActivationRequest request) {

        // 1. Retrieve virtual card
        VirtualCard card = virtualCardRepository
            .findById(cardId)
            .orElseThrow(() -> new CardNotFoundException(
                "Virtual card not found"
            ));

        // 2. Hash PIN using BCrypt
        String hashedPin =
                passwordEncoder.encode(request.getPin());

        // 3. Update card details
        card.setPinHash(hashedPin);
        card.setActive(true);

        // 4. Save updated card
        virtualCardRepository.save(card);

        // 5. Return response
        return new CardActivationResponse(
            "Card activated successfully"
        );
    }

    public CardResponse getCardById(Long cardId) {
        VirtualCard card = virtualCardRepository
            .findById(cardId)
            .orElseThrow(() -> new CardNotFoundException(
                "Virtual card not found"
            ));

        return new CardResponse(
            card.getId(),
            card.getCardTier(),
            card.getCreditLimit(),
            card.getExpiryDate(),
            card.isActive()
        );
    }
}
