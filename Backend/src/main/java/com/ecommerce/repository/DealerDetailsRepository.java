package com.ecommerce.repository;

import com.ecommerce.entity.DealerDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DealerDetailsRepository extends JpaRepository<DealerDetails, Long> {
    Optional<DealerDetails> findByUserId(Long userId);
    void deleteByUserId(Long userId);
}
