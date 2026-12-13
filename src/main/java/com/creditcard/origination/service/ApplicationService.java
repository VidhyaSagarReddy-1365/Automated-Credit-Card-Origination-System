
package com.creditcard.origination.service;

import com.creditcard.origination.DTO.ApplicationRequest;
import com.creditcard.origination.DTO.ApplicationResponse;
import com.creditcard.origination.entity.Application;
import com.creditcard.origination.entity.VirtualCard;
import com.creditcard.origination.enums.ApplicationStatus;
import com.creditcard.origination.enums.CardTier;
import com.creditcard.origination.repository.ApplicationRepository;
import com.creditcard.origination.repository.VirtualCardRepository;
import com.creditcard.origination.exception.DuplicateApplicationException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.security.SecureRandom;
import java.util.Locale;

@Service
public class ApplicationService {

    @Autowired
    private ApplicationRepository applicationRepository;

    @Autowired
    private VirtualCardRepository virtualCardRepository;

    private final SecureRandom random = new SecureRandom();

    @Transactional
    public ApplicationResponse submitApplication(
            ApplicationRequest request) {

        // 1. Check duplicate approved application
        if (applicationRepository.existsByNationalIdAndStatus(
                request.getNationalId(),
                ApplicationStatus.APPROVED)) {

            throw new DuplicateApplicationException(
                "An approved application already exists"
            );
        }

        // 2. Convert DTO into Entity
        Application application = new Application();

        application.setApplicantName(request.getApplicantName());
        application.setEmail(request.getEmail());
        application.setNationalId(request.getNationalId());
        application.setAnnualIncome(request.getAnnualIncome());
        application.setCreditScore(request.getCreditScore());

        // 3. Check credit score
        if (request.getCreditScore() < 600) {
            return rejectApplication(
                application,
                "Credit score is below 600"
            );
        }

        // 4. Check annual income
        if (request.getAnnualIncome().compareTo(
                new BigDecimal("20000")) < 0) {

            return rejectApplication(
                application,
                "Annual income is below 20000"
            );
        }

        // 5. Approve application
        application.setStatus(ApplicationStatus.APPROVED);

        Application savedApplication =
                applicationRepository.save(application);

        // 6. Determine card tier and credit limit
        CardTier cardTier;
        BigDecimal creditLimit;

        if (request.getAnnualIncome().compareTo(
                new BigDecimal("80000")) >= 0) {

            cardTier = CardTier.PREMIUM;
            creditLimit = new BigDecimal("10000");

        } else {

            cardTier = CardTier.STANDARD;
            creditLimit = new BigDecimal("3000");
        }

        // 7. Create virtual card
        VirtualCard card = new VirtualCard();

        card.setApplication(savedApplication);
        card.setCardNumber(generateCardNumber());
        card.setExpiryDate(LocalDate.now().plusYears(3));
        card.setCvv(generateCvv());
        card.setCardTier(cardTier);
        card.setCreditLimit(creditLimit);
        card.setActive(false);

        // 8. Save virtual card
        VirtualCard savedCard =
                virtualCardRepository.save(card);

        // 9. Return response DTO
        return new ApplicationResponse(
            savedApplication.getId(),
            ApplicationStatus.APPROVED,
            savedCard.getId(),
            savedCard.getCardTier(),
            savedCard.getCreditLimit(),
            null
        );
    }

    // Method for rejecting applications
    private ApplicationResponse rejectApplication(
            Application application, String reason) {

        application.setStatus(ApplicationStatus.REJECTED);
        application.setRejectionReason(reason);

        Application savedApplication =
                applicationRepository.save(application);

        return new ApplicationResponse(
            savedApplication.getId(),
            ApplicationStatus.REJECTED,
            null,
            null,
            null,
            reason
        );
    }

    // Method for generating a simulated card number
    private String generateCardNumber() {

        String cardNumber;

        do {
            StringBuilder number = new StringBuilder("9");

            for (int i = 0; i < 15; i++) {
                number.append(random.nextInt(10));
            }

            cardNumber = number.toString();

        } while (
            virtualCardRepository.existsByCardNumber(cardNumber)
        );

        return cardNumber;
    }

    // Method for generating 3-digit CVV
    private String generateCvv() {

        return String.format(
            Locale.ROOT,
            "%03d",
            random.nextInt(1000)
        );
    }
}
