package com.edw.service;

import com.edw.model.Customer;
import com.edw.repository.CustomerRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@ApplicationScoped
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Inject
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> listAll() {
        return customerRepository.listAll();
    }

    public Customer findById(Integer id) {
        return customerRepository.findById(id);
    }

    @Transactional
    public Integer create(String customerName) {
        Customer customer = new Customer();
        customer.setCustomerName(customerName);
        customerRepository.persist(customer);
        return customer.getCustomerId();
    }

    @Transactional
    public boolean update(Integer id, String customerName) {
        Customer customer = customerRepository.findById(id);
        if (customer == null) {
            return false;
        }
        customer.setCustomerName(customerName);
        return true;
    }

    @Transactional
    public boolean deleteById(Integer id) {
        return customerRepository.deleteById(id);
    }
}
