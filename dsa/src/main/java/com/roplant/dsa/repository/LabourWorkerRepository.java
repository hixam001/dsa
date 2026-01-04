package com.roplant.dsa.repository;

import com.roplant.dsa.model.LabourWorker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface LabourWorkerRepository extends JpaRepository<LabourWorker, UUID> {
}
