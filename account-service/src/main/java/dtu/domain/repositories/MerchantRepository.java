package dtu.domain.repositories;

import java.util.Optional;

import org.jmolecules.ddd.annotation.Repository;

import messaging.MessageQueue;
import dtu.domain.aggregate.Merchant;
import dtu.domain.aggregate.MerchantId;

@Repository
public class MerchantRepository {
	private MerchantEventStore eventStore;

	public MerchantRepository(MessageQueue bus) {
		eventStore = new MerchantEventStore(bus);
	}

	public Optional<Merchant> getById(MerchantId merchantId) {
		if (!eventStore.hasEventsFor(merchantId)) {
			return Optional.empty();
		}
		return Optional.of(Merchant.createFromEvents(eventStore.getEventsFor(merchantId)));
	}

	public void save(Merchant merchant) {
		eventStore.addEvents(merchant.getMerchantId(), merchant.getAppliedEvents());
		merchant.clearAppliedEvents();
	}
}
