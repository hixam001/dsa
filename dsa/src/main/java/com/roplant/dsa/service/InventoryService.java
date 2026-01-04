package com.roplant.dsa.service;

import com.roplant.dsa.model.*;
import com.roplant.dsa.repository.*;
import com.roplant.dsa.dsa.CustomStack;
import com.roplant.dsa.enums.TransactionType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class InventoryService {

    @Autowired
    private InventoryRepository invRepo;
    @Autowired
    private EquipmentTransactionRepository transRepo;
    @Autowired
    private StockManagerRepository stockRepo;
    @Autowired
    private VendorRepository vendorRepo;
    @Autowired
    private LabourWorkerRepository labourRepo;

    // DSA Integration: Stack for Undo
    private CustomStack<EquipmentTransaction> undoStack = new CustomStack<>();

    public List<Inventory> getAllItems() {
        return invRepo.findAll();
    }

    public Inventory createItem(Inventory item) {
        return invRepo.save(item);
    }

    @Transactional
    public EquipmentTransaction createProviderTransaction(UUID stockMgrId, UUID vendorId, UUID itemId, int quantity) {
        StockManager mgr = stockRepo.findById(stockMgrId).orElseThrow();
        Vendor vendor = vendorRepo.findById(vendorId).orElseThrow();
        Inventory item = invRepo.findById(itemId).orElseThrow();

        EquipmentTransaction tx = new EquipmentTransaction();
        tx.setItem(item);
        tx.setRequester(mgr);
        tx.setVendorProvider(vendor);
        tx.setQuantity(quantity);
        tx.setType(TransactionType.PROVIDE);
        tx.setTransactionDate(LocalDateTime.now());
        tx.setStatus("PENDING");

        BigDecimal totalCost = item.getUnitPrice().multiply(BigDecimal.valueOf(quantity));
        tx.setCost(totalCost);

        EquipmentTransaction savedTx = transRepo.save(tx);
        undoStack.push(savedTx); // Push to Stack
        return savedTx;
    }

    @Transactional
    public EquipmentTransaction createChangeTransaction(UUID stockMgrId, UUID labourId, UUID itemId, int quantity) {
        StockManager mgr = stockRepo.findById(stockMgrId).orElseThrow();
        LabourWorker labour = labourRepo.findById(labourId).orElseThrow();
        Inventory item = invRepo.findById(itemId).orElseThrow();

        EquipmentTransaction tx = new EquipmentTransaction();
        tx.setItem(item);
        tx.setRequester(mgr);
        tx.setLabourProvider(labour);
        tx.setQuantity(quantity);
        tx.setType(TransactionType.CHANGE);
        tx.setTransactionDate(LocalDateTime.now());
        tx.setStatus("PENDING");

        // Example: Labour cost is 20% of item value
        BigDecimal labourCost = item.getUnitPrice().multiply(BigDecimal.valueOf(quantity))
                .multiply(BigDecimal.valueOf(0.2));
        tx.setCost(labourCost);

        EquipmentTransaction savedTx = transRepo.save(tx);
        undoStack.push(savedTx); // Push to Stack
        return savedTx;
    }

    // New Method for Undo
    @Transactional
    public void undoLastTransaction() {
        if (!undoStack.isEmpty()) {
            EquipmentTransaction lastTx = undoStack.pop();
            // In a real app, we would revert the status or delete it.
            // Here we just mark it as CANCELLED or delete.
            // For simplicity, let's delete it if it's still PENDING.
            if ("PENDING".equals(lastTx.getStatus())) {
                transRepo.delete(lastTx);
            }
        }
    }

    @Transactional
    public EquipmentTransaction completeTransaction(UUID txId) {
        EquipmentTransaction tx = transRepo.findById(txId).orElseThrow();
        Inventory item = tx.getItem();

        if ("COMPLETED".equals(tx.getStatus()))
            return tx;

        if (tx.getType() == TransactionType.PROVIDE) {
            item.setQuantity(item.getQuantity() + tx.getQuantity());
            Vendor v = tx.getVendorProvider();
            v.setVendorBalance(v.getVendorBalance().add(tx.getCost()));
            vendorRepo.save(v);
        } else {
            item.setQuantity(item.getQuantity() - tx.getQuantity());
            LabourWorker l = tx.getLabourProvider();
            l.setLabourBalance(l.getLabourBalance().add(tx.getCost()));
            labourRepo.save(l);
        }

        invRepo.save(item);
        tx.setStatus("COMPLETED");
        tx.setEffectiveDate(LocalDateTime.now());
        return transRepo.save(tx);
    }
}
