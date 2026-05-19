package dtu.domain.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Value;
import dtu.domain.aggregate.CustomerId;

@Value
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CustomerRegistered extends CustomerEvent {
    private CustomerId customerId;
    private String firstName;
    private String lastName;
    private String cprNumber;
    private String bankAccountId;
}
