package dtu.domain.events;

import lombok.Getter;
import messaging.Event;
import dtu.domain.aggregate.CustomerId;

public abstract class CustomerTokenEvent extends Event {
    private static long versionCount = 1;

    @Getter
    private final long version = versionCount++;

    public abstract CustomerId getCustomerId();
}
