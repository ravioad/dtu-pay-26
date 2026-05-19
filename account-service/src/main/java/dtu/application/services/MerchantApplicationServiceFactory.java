package dtu.application.services;

import dtu.domain.service.MerchantService;
import dtu.domain.service.MerchantServiceFactory;
import messaging.MessageQueue;
import messaging.implementations.RabbitMqQueue;

public class MerchantApplicationServiceFactory {
    static MerchantApplicationService service = null;

	public MerchantApplicationService getService() {
		if (service != null) {
			return service;
		}

        MessageQueue eventBus = new RabbitMqQueue();
        MerchantService merchantService = new MerchantServiceFactory().getService();
		service = new MerchantApplicationService(merchantService, eventBus);

		return service;
	}
}
