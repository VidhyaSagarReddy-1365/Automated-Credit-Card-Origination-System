
package com.creditcard.origination.repository;

import com.creditcard.origination.entity.VirtualCard;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VirtualCardRepository
        extends JpaRepository<VirtualCard, Long> {

    boolean existsByCardNumber(String cardNumber);
}
