package dtu.domain.repositories;

import dtu.domain.aggregate.MerchantId;

public class MerchantReadModel {
	private MerchantId merchantId;

	public void setMerchantId(MerchantId merchantId) {
		this.merchantId = merchantId;
	}

	public MerchantId getMerchantId() {
		return merchantId;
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