package dtu.domain.repositories;

import org.jmolecules.ddd.annotation.Repository;

import messaging.MessageQueue;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.CustomerTokens;

@Repository
public class CustomerTokensRepository {
    private CustomerTokensEventStore eventStore;

    public CustomerTokensRepository(MessageQueue bus) {
        eventStore = new CustomerTokensEventStore(bus);
    }

    public CustomerTokens getOrCreateById(CustomerId customerId) {
        if (!eventStore.hasEventsFor(customerId)) {
            return CustomerTokens.create(customerId);
        }

        return CustomerTokens.createFromEvents(eventStore.getEventsFor(customerId));
    }

    public void save(CustomerTokens customerTokens) {
        eventStore.addEvents(customerTokens.getCustomerId(), customerTokens.getAppliedEvents());
        customerTokens.clearAppliedEvents();
    }
}
