
package com.creditcard.origination.controller;

import com.creditcard.origination.DTO.CardActivationRequest;
import com.creditcard.origination.DTO.CardActivationResponse;
import com.creditcard.origination.DTO.CardResponse;
import com.creditcard.origination.service.VirtualCardService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cards")
public class VirtualCardController {

    @Autowired
    private VirtualCardService virtualCardService;

    @PostMapping("/{cardId}/activate")
    public ResponseEntity<CardActivationResponse> activateCard(
            @PathVariable("cardId") Long cardId,
            @Valid @RequestBody CardActivationRequest request) {

        CardActivationResponse response =
                virtualCardService.activateCard(cardId, request);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{cardId}")
    public ResponseEntity<CardResponse> getCardById(
            @PathVariable("cardId") Long cardId) {

        CardResponse response =
                virtualCardService.getCardById(cardId);

        return ResponseEntity.ok(response);
    }
}
