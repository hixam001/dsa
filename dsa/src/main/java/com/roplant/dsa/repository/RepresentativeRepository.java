package com.roplant.dsa.repository;

import com.roplant.dsa.model.Representative;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface RepresentativeRepository extends JpaRepository<Representative, UUID> {
    Representative findByCnic(String cnic);
}
