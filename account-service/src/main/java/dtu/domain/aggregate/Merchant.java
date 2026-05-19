package dtu.domain.aggregate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import dtu.domain.events.MerchantEvent;
import dtu.domain.events.MerchantRegistered;
import dtu.domain.events.MerchantUnregistered;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;

@AggregateRoot
@Getter
public class Merchant {
	@Identity
	private MerchantId merchantId;
	private String firstName;
	private String lastName;
	private String cprNumber;
	private String bankAccountId;

	@Setter(AccessLevel.NONE)
	private List<MerchantEvent> appliedEvents = new ArrayList<MerchantEvent>();

	private Map<Class<? extends MerchantEvent>, Consumer<MerchantEvent>> handlers = new HashMap<>();

	public static Merchant create(String firstName, String lastName, String cprNumber, String bankAccountId) {
		MerchantId merchantId = new MerchantId(UUID.randomUUID());
		MerchantRegistered event = new MerchantRegistered(merchantId, firstName, lastName, cprNumber, bankAccountId);
		Merchant merchant = new Merchant();
		merchant.merchantId = event.getMerchantId();
		merchant.appliedEvents.add(event);
		return merchant;
	}

	public static Merchant createFromEvents(Stream<MerchantEvent> events) {
		Merchant merchant = new Merchant();
		merchant.applyEvents(events);
		return merchant;
	}

	public Merchant() {
		registerEventHandlers();
	}

	private void registerEventHandlers() {
		handlers.put(MerchantRegistered.class, e -> apply((MerchantRegistered) e));
		handlers.put(MerchantUnregistered.class, e -> apply((MerchantUnregistered) e));
	}

	/* Business Logic */

	public void unregister() {
		MerchantUnregistered event = new MerchantUnregistered(this.merchantId);
		this.appliedEvents.add(event);
	}

	/* Event Handling */

	private void applyEvents(Stream<MerchantEvent> events) throws Error {
		events.forEachOrdered(e -> {
			this.applyEvent(e);
		});

		if (this.getMerchantId() == null) {
			throw new Error("Merchant does not exist");
		}
	}

	private void applyEvent(MerchantEvent e) {
		handlers.getOrDefault(e.getClass(), this::missingHandler).accept(e);
	}

	private void missingHandler(MerchantEvent e) {
		throw new Error("Handler for event " + e + " missing");
	}

	private void apply(MerchantRegistered event) {
		merchantId = event.getMerchantId();
		firstName = event.getFirstName();
		lastName = event.getLastName();
		cprNumber = event.getCprNumber();
		bankAccountId = event.getBankAccountId();
	}

	private void apply(MerchantUnregistered event) {
		// Do nothing for now
	}

	public void clearAppliedEvents() {
		appliedEvents.clear();
	}
}
