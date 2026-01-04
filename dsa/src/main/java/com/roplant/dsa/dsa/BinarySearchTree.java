package com.roplant.dsa.dsa;

import com.roplant.dsa.model.Customer;

public class BinarySearchTree {

    private class Node {
        String cnic; // Key
        Customer customer; // Value
        Node left, right;

        Node(String cnic, Customer customer) {
            this.cnic = cnic;
            this.customer = customer;
            this.left = this.right = null;
        }
    }

    private Node root;

    public void insert(String cnic, Customer customer) {
        root = insertRec(root, cnic, customer);
    }

    private Node insertRec(Node root, String cnic, Customer customer) {
        if (root == null) {
            root = new Node(cnic, customer);
            return root;
        }

        // Compare Strings lexicographically
        if (cnic.compareTo(root.cnic) < 0) {
            root.left = insertRec(root.left, cnic, customer);
        } else if (cnic.compareTo(root.cnic) > 0) {
            root.right = insertRec(root.right, cnic, customer);
        }
        // If equal, we update or ignore (assuming unique CNIC)
        return root;
    }

    public Customer search(String cnic) {
        return searchRec(root, cnic);
    }

    private Customer searchRec(Node root, String cnic) {
        if (root == null)
            return null;
        if (root.cnic.equals(cnic))
            return root.customer;

        if (cnic.compareTo(root.cnic) < 0)
            return searchRec(root.left, cnic);

        return searchRec(root.right, cnic);
    }
}
