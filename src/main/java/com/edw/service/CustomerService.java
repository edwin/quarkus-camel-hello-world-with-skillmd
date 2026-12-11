package com.edw.service;

import com.edw.model.Customer;
import com.edw.repository.CustomerRepository;
import io.quarkus.panache.common.Page;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;

import java.util.List;

@ApplicationScoped
public class CustomerService {

    private final CustomerRepository customerRepository;

    private Logger logger = org.slf4j.LoggerFactory.getLogger(CustomerService.class);

    @Inject
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    private static final int DEFAULT_PAGE_SIZE = 10;

    public List<Customer> listAll(Integer page) {

        logger.debug("querying all customers");

        int pageIndex = (page == null) ? 0 : page;
        return customerRepository.findAll(Sort.ascending("customerId"))
                .page(Page.of(pageIndex, DEFAULT_PAGE_SIZE))
                .list();
    }

    public Customer findById(Integer id) {
        return customerRepository.findById(id);
    }

    @Transactional
    public Integer create(String customerName) {

        logger.debug("creating customer");

        Customer customer = new Customer();
        customer.setCustomerName(customerName);
        customerRepository.persist(customer);
        return customer.getCustomerId();
    }

    @Transactional
    public boolean update(Integer id, String customerName) {

        logger.debug("update customer by id");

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
