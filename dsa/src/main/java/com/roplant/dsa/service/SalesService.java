package com.roplant.dsa.service;

import com.roplant.dsa.enums.ProductionStatus;
import com.roplant.dsa.model.Representative;
import com.roplant.dsa.model.Production;
import com.roplant.dsa.model.Bill;
import com.roplant.dsa.model.Customer;
import com.roplant.dsa.model.RefillRequest;

import com.roplant.dsa.repository.BillRepository;
import com.roplant.dsa.repository.CustomerRepository;
import com.roplant.dsa.repository.ProductionRepository; // Added this
import com.roplant.dsa.repository.RefillRequestRepository;
import com.roplant.dsa.repository.RepresentativeRepository;
import com.roplant.dsa.dsa.MergeSort;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.List;

@Service
public class SalesService {

    @Autowired
    private RefillRequestRepository refillRepo;
    @Autowired
    private ProductionRepository prodRepo;
    @Autowired
    private CustomerRepository custRepo;
    @Autowired
    private RepresentativeRepository repRepo;
    @Autowired
    private BillRepository billRepo;

    // DSA Integration: Merge Sort
    private MergeSort<RefillRequest> mergeSorter = new MergeSort<>();

    // UC-10: Request Refill
    @Transactional
    public RefillRequest createRefill(UUID customerId, int bottles) {
        // Check Water Availability
        boolean hasWater = prodRepo.findAll().stream()
                .anyMatch(p -> p.getStatus() == ProductionStatus.COMPLETED);

        if (!hasWater)
            throw new RuntimeException("No water available for refill");

        Customer cust = custRepo.findById(customerId).orElseThrow();

        RefillRequest req = new RefillRequest();
        req.setCustomer(cust);
        req.setBottleCount(bottles);
        req.setStatus("PENDING");
        req.setPaymentStatus("UNPAID");
        req.setTransactionDate(LocalDateTime.now());

        // Price Calculation (e.g., 50.00 per bottle)
        req.setTotalAmount(BigDecimal.valueOf(50).multiply(BigDecimal.valueOf(bottles)));

        return refillRepo.save(req);
    }

    // Reporting: Get Requests Sorted by Amount (Highest First)
    public List<RefillRequest> getRequestsSortedByAmount() {
        List<RefillRequest> requests = refillRepo.findAll();
        // Manual Sort
        mergeSorter.sort(requests, (r1, r2) -> r2.getTotalAmount().compareTo(r1.getTotalAmount()));
        return requests;
    }

    // UC-14: Pay Bill & Update Records
    @Transactional
    public RefillRequest payBill(UUID reqId, UUID repId) {
        RefillRequest req = refillRepo.findById(reqId).orElseThrow();
        Representative rep = repRepo.findById(repId).orElseThrow();

        // 1. Financials: Increase Rep Balance
        rep.setRepresentativeBalance(rep.getRepresentativeBalance().add(req.getTotalAmount()));
        repRepo.save(rep);

        // 2. Create Permanent Bill Record (Audit Trail)
        Bill bill = new Bill();
        bill.setRefillRequest(req);
        bill.setCustomer(req.getCustomer());
        bill.setRepresentative(rep);
        bill.setTotalAmount(req.getTotalAmount());
        bill.setBillingDate(LocalDateTime.now());
        bill.setPaymentStatus("PAID");
        billRepo.save(bill);

        // 3. Update Request Status
        req.setRepresentative(rep);
        req.setPaymentStatus("PAID");
        req.setEffectiveDate(LocalDateTime.now());
        req.setStatus("FILLED");

        return refillRepo.save(req);
    }
}
