package dtu.domain.events;

import lombok.Getter;
import messaging.Event;
import dtu.domain.aggregate.MerchantId;

public abstract class MerchantEvent extends Event {
	private static long versionCount = 1;
	
	@Getter
	private final long version = versionCount++;
			
    public abstract MerchantId getMerchantId();
}
