package service;

import model.Customer;
import java.util.*;

public class CustomerService {
    private static final Map<String, Customer> customerDatabase = new HashMap<>();
    private static CustomerService customerService = null;

    private CustomerService() {}

    public static CustomerService getInstance() { 
        if (customerService == null) {
            customerService = new CustomerService();
        }
        return customerService;
    }

    public static void addCustomer(String email, String firstName, String lastName) {
        Customer customer = new Customer(firstName, lastName, email);
        saveCustomer(customer);
    }

    public static Customer getCustomer(String customerEmail) {
        return customerDatabase.get(customerEmail);
    }

    public static Collection<Customer> getAllCustomers() {
        return customerDatabase.values();
    }

    private static void saveCustomer(Customer customer) {
        customerDatabase.put(customer.getEmail(), customer);
    }
}
