package com.ecommerce.repository;

import com.ecommerce.entity.SupplierDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface SupplierDetailsRepository extends JpaRepository<SupplierDetails, Long> {
    Optional<SupplierDetails> findByUserId(Long userId);
    void deleteByUserId(Long userId);
}
