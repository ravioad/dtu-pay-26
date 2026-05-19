package dtu.domain.repositories;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jmolecules.ddd.annotation.Repository;

import dtu.domain.EventTypes;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.events.MerchantRegistered;
import dtu.domain.events.MerchantUnregistered;
import messaging.MessageQueue;

@Repository
public class MerchantReadRepository {
	private Map<MerchantId, MerchantReadModel> merchants = new HashMap<>();

	public MerchantReadRepository(MessageQueue eventQueue) {
		eventQueue.addHandler(EventTypes.MERCHANT_REGISTERED, 
			e -> apply(e.getArgument(0, MerchantRegistered.class)));
		eventQueue.addHandler(EventTypes.MERCHANT_UNREGISTERED,
			e -> apply(e.getArgument(0, MerchantUnregistered.class)));
	}

	public List<MerchantReadModel> getAllMerchants() {
		return new ArrayList<>(merchants.values());
	}

	public Optional<MerchantReadModel> getMerchantById(MerchantId merchantId) {
		MerchantReadModel merchant = merchants.get(merchantId);
		return Optional.ofNullable(merchant);
	}

	public Optional<MerchantReadModel> getMerchantByCprNumber(String cprNumber) {
		return merchants.values().stream()
			.filter(merchant -> cprNumber.equals(merchant.getCprNumber()))
			.findFirst();
	}

	public void apply(MerchantRegistered event) {
		MerchantReadModel model = new MerchantReadModel();
		model.setMerchantId(event.getMerchantId());
		model.setFirstName(event.getFirstName());
		model.setLastName(event.getLastName());
		model.setCprNumber(event.getCprNumber());
		model.setBankAccountId(event.getBankAccountId());
		merchants.put(event.getMerchantId(), model);
	}

	public void apply(MerchantUnregistered event) {
		merchants.remove(event.getMerchantId());
	}
}
