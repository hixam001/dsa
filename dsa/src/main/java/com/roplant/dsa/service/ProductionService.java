package com.roplant.dsa.service;

import com.roplant.dsa.enums.ProductionStatus;
import com.roplant.dsa.model.Process;
import com.roplant.dsa.model.Production;
import com.roplant.dsa.model.ProductionManager;
import com.roplant.dsa.repository.ProcessRepository;
import com.roplant.dsa.repository.ProductionManagerRepository;
import com.roplant.dsa.repository.ProductionRepository;
import com.roplant.dsa.dsa.Graph;
import com.roplant.dsa.dsa.CustomLinkedList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import jakarta.annotation.PostConstruct;

@Service
public class ProductionService {

    @Autowired
    private ProductionRepository prodRepo;
    @Autowired
    private ProductionManagerRepository managerRepo;
    @Autowired
    private ProcessRepository processRepo;

    // DSA Integration: Graph for Process Validation
    private Graph<ProductionStatus> productionGraph;

    // DSA Integration: List of steps using CustomLinkedList
    private CustomLinkedList<ProductionStatus> productionSteps;

    @PostConstruct
    public void init() {
        // Initialize Graph dependencies
        productionGraph = new Graph<>();
        productionGraph.addEdge(ProductionStatus.EXTRACTING, ProductionStatus.FILTERING, false);
        productionGraph.addEdge(ProductionStatus.FILTERING, ProductionStatus.RO_PROCESS, false);
        productionGraph.addEdge(ProductionStatus.RO_PROCESS, ProductionStatus.MINERAL_ADDITION, false);
        productionGraph.addEdge(ProductionStatus.MINERAL_ADDITION, ProductionStatus.BOTTLING, false);
        productionGraph.addEdge(ProductionStatus.BOTTLING, ProductionStatus.COMPLETED, false);

        // Initialize LinkedList of steps purely for iteration demonstration
        productionSteps = new CustomLinkedList<>();
        productionSteps.add(ProductionStatus.EXTRACTING);
        productionSteps.add(ProductionStatus.FILTERING);
        productionSteps.add(ProductionStatus.RO_PROCESS);
        productionSteps.add(ProductionStatus.MINERAL_ADDITION);
        productionSteps.add(ProductionStatus.BOTTLING);
        productionSteps.add(ProductionStatus.COMPLETED);
    }

    public List<ProductionStatus> getProcessFlow(ProductionStatus start) {
        // Use DFS to show possible future steps from a state
        return productionGraph.dfs(start);
    }

    // UC-01: Start Water Extraction
    @Transactional
    public Production startProduction(UUID managerId) {
        ProductionManager manager = managerRepo.findById(managerId)
                .orElseThrow(() -> new RuntimeException("Manager not found"));

        Production prod = new Production();
        prod.setManager(manager);
        prod.setStartTime(LocalDateTime.now());
        prod.setStatus(ProductionStatus.EXTRACTING);
        // Simple batch number generation logic
        prod.setBatchNumber(System.currentTimeMillis() / 1000);

        return prodRepo.save(prod);
    }

    // UC-02, UC-03, UC-04: Update Status & Log Process
    @Transactional
    public Production updateStatus(UUID productionId, ProductionStatus newStatus) {
        Production prod = prodRepo.findById(productionId)
                .orElseThrow(() -> new RuntimeException("Production not found"));

        // Validate Transition using Graph logic?
        // For now simple implementation.

        // 1. Update Main Production Status
        prod.setStatus(newStatus);
        if (newStatus == ProductionStatus.COMPLETED) {
            prod.setEndTime(LocalDateTime.now());
        }
        Production savedProd = prodRepo.save(prod);

        // 2. Create Process Log Entry
        Process proc = new Process();
        proc.setProduction(savedProd);
        proc.setName(newStatus.name()); // e.g., "FILTERING"
        proc.setDescription("Status changed to " + newStatus);
        proc.setStartTime(LocalDateTime.now());
        // Using enum ordinal as sequence (0=EXTRACTING, 1=FILTERING...)
        proc.setSequenceOrder(newStatus.ordinal());

        processRepo.save(proc);

        return savedProd;
    }

    public List<Production> getAll() {
        return prodRepo.findAll();
    }
}
