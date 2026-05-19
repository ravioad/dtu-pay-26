package dtu.domain.service;

import java.util.List;
import java.util.Optional;

import org.jmolecules.ddd.annotation.Service;

import dtu.domain.aggregate.Merchant;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.repositories.MerchantReadRepository;
import dtu.domain.repositories.MerchantReadModel;
import dtu.exceptions.MerchantException;
import dtu.domain.repositories.MerchantRepository;

@Service
public class MerchantService {
	private MerchantRepository repository;
	private MerchantReadRepository readRepository;

	public MerchantService(MerchantRepository repository, MerchantReadRepository readRepository) {
		this.readRepository = readRepository;
		this.repository = repository;
	}

	/* Command Operations */

	public MerchantId register(String firstname, String lastname, String cprNumber, String bankAccountId) throws MerchantException {
		Optional<MerchantReadModel> existingMerchant = readRepository.getMerchantByCprNumber(cprNumber);
		if (existingMerchant.isPresent()) {
			throw new MerchantException("Merchant with CPR number \"" + cprNumber + "\" is already registered");
		}
		Merchant merchant = Merchant.create(firstname, lastname, cprNumber, bankAccountId);
		repository.save(merchant);
		return merchant.getMerchantId();
	}

	public void unregister(MerchantId merchantId) throws MerchantException {
		Optional<Merchant> maybeMerchant = repository.getById(merchantId);
		if (maybeMerchant.isEmpty()) {
			throw new MerchantException("Merchant with ID \"" + merchantId.toString() + "\" does not exist.");
		}
		Merchant merchant = maybeMerchant.get();
		merchant.unregister();
		repository.save(merchant);
	}

	/* Query Operations */

	public List<MerchantReadModel> getAllMerchants() {
		return readRepository.getAllMerchants();
	}

	public Optional<MerchantReadModel> getMerchantById(MerchantId merchantId) {
		return readRepository.getMerchantById(merchantId);
	}

	public Optional<MerchantReadModel> getMerchantByCprNumber(String cprNumber) {
		return readRepository.getMerchantByCprNumber(cprNumber);
	}
}
