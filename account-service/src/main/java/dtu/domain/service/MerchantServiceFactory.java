package dtu.domain.service;

import dtu.domain.repositories.MerchantReadRepository;
import dtu.domain.repositories.MerchantRepository;
import messaging.MessageQueue;
import messaging.implementations.MessageQueueSync;

public class MerchantServiceFactory {
	static MerchantService service = null;

	public MerchantService getService() {
		if (service != null) {
			return service;
		}

		MessageQueue eventBus = new MessageQueueSync();
		MerchantRepository merchantRepository = new MerchantRepository(eventBus);
		MerchantReadRepository merchantReadRepository = new MerchantReadRepository(eventBus);
		service = new MerchantService(merchantRepository, merchantReadRepository);

		return service;
	}
}
