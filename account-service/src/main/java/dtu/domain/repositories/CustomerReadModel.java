package dtu.domain.repositories;

import dtu.domain.aggregate.CustomerId;

public class CustomerReadModel {
	private CustomerId customerId;

	public void setCustomerId(CustomerId customerId) {
		this.customerId = customerId;
	}

	public CustomerId getCustomerId() {
		return customerId;
	}

	private String firstName;

	public String getFirstName() {
		return firstName;
	}

	public void setFirstName(String firstName) {
		this.firstName = firstName;
	}

	private String lastName;

	public String getLastName() {
		return lastName;
	}

	public void setLastName(String lastName) {
		this.lastName = lastName;
	}

	private String cprNumber;

	public String getCprNumber() {
		return cprNumber;
	}

	public void setCprNumber(String cprNumber) {
		this.cprNumber = cprNumber;
	}

	private String bankAccountId;

	public String getBankAccountId() {
		return bankAccountId;
	}

	public void setBankAccountId(String bankAccountId) {
		this.bankAccountId = bankAccountId;
	}
}