package dtu.domain.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Value;
import dtu.domain.aggregate.MerchantId;

@Value
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class MerchantUnregistered extends MerchantEvent {
	private MerchantId merchantId;
}
