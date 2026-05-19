package dtu.domain.events;

import lombok.Getter;
import messaging.Event;
import dtu.domain.aggregate.PaymentId;

public abstract class PaymentEvent extends Event {
    private static long versionCount = 1;

    @Getter
    private final long version = versionCount++;

    public abstract PaymentId getPaymentId();
}
