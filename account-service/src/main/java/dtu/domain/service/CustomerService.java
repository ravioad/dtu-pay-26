package dtu.domain.service;

import java.util.List;
import java.util.Optional;

import org.jmolecules.ddd.annotation.Service;

import dtu.domain.aggregate.Customer;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.repositories.CustomerReadRepository;
import dtu.domain.repositories.CustomerReadModel;
import dtu.domain.repositories.CustomerRepository;
import dtu.exceptions.CustomerException;

@Service
public class CustomerService {
	private CustomerRepository repository;
	private CustomerReadRepository readRepository;

	public CustomerService(CustomerRepository repository, CustomerReadRepository readRepository) {
		this.readRepository = readRepository;
		this.repository = repository;
	}

	/* Command Operations */

	public CustomerId register(String firstname, String lastname, String cprNumber, String bankAccountId) throws CustomerException {
		Optional<CustomerReadModel> existingCustomer = readRepository.getCustomerByCprNumber(cprNumber);
		if (existingCustomer.isPresent()) {
			throw new CustomerException("Customer with CPR number \"" + cprNumber + "\" is already registered");
		}
		Customer customer = Customer.create(firstname, lastname, cprNumber, bankAccountId);
		repository.save(customer);
		return customer.getCustomerId(); // we return the entire customer so that the application service can get
											// whatever it needs from it
	}

	public void unregister(CustomerId customerId) throws CustomerException {
		Optional<Customer> maybeCustomer = repository.getById(customerId);
		if (maybeCustomer.isEmpty()) {
			throw new CustomerException("Customer with ID \"" + customerId.toString() + "\" does not exist.");
		}
		Customer customer = maybeCustomer.get();
		customer.unregister();
		repository.save(customer);
	}

	/* Query Operations */

	public List<CustomerReadModel> getAllCustomers() {
		return readRepository.getAllCustomers();
	}

	public Optional<CustomerReadModel> getCustomerById(CustomerId customerId) {
		return readRepository.getCustomerById(customerId);
	}

	public Optional<CustomerReadModel> getCustomerByCprNumber(String cprNumber) {
		return readRepository.getCustomerByCprNumber(cprNumber);
	}
}
