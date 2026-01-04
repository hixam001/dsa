package com.roplant.dsa.service;

import com.roplant.dsa.model.Customer;
import com.roplant.dsa.repository.CustomerRepository;
import com.roplant.dsa.dsa.BinarySearchTree;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import jakarta.annotation.PostConstruct;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    private final Path fileStorageLocation = Paths.get("uploads").toAbsolutePath().normalize();

    // DSA Integration: BST for Customer Search
    private BinarySearchTree customerBst;

    public CustomerService() {
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    @PostConstruct
    public void init() {
        customerBst = new BinarySearchTree();
        // Load existing customers into BST (simulated cache)
        List<Customer> customers = customerRepository.findAll();
        for (Customer c : customers) {
            if (c.getCnic() != null) {
                customerBst.insert(c.getCnic(), c);
            }
        }
    }

    public Customer searchByCnic(String cnic) {
        return customerBst.search(cnic);
    }

    public void refreshCache() {
        init();
    }

    public String uploadClientImage(UUID customerId, MultipartFile file) {
        // Check if customer exists
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found with id " + customerId));

        // Normalize file name
        String fileName = "customer_" + customerId + "_" + file.getOriginalFilename();

        try {
            // Copy file to the target location (Replacing existing file with the same name)
            Path targetLocation = this.fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            // Update Customer record
            String filePath = targetLocation.toString();
            customer.setClientImagePath(filePath);
            customerRepository.save(customer);

            // Update BST as well if necessary
            if (customer.getCnic() != null)
                customerBst.insert(customer.getCnic(), customer);

            return filePath;
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + fileName + ". Please try again!", ex);
        }
    }
}
