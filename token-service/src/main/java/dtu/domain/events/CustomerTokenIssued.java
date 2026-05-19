package dtu.domain.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Value;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.TokenId;

@Value
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class CustomerTokenIssued extends CustomerTokenEvent {
    private CustomerId customerId;
    private TokenId tokenId;
}
