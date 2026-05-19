package dtu.domain.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Value;
import dtu.domain.aggregate.CustomerId;

@Value
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CustomerUnregistered extends CustomerEvent {
	private CustomerId customerId;
}
