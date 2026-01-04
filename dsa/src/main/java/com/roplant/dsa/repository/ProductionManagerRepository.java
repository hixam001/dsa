package com.roplant.dsa.repository;

import com.roplant.dsa.model.ProductionManager;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface ProductionManagerRepository extends JpaRepository<ProductionManager, UUID> {
}
