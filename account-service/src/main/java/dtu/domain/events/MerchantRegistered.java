package dtu.domain.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Value;
import dtu.domain.aggregate.MerchantId;

@Value
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class MerchantRegistered extends MerchantEvent {
    private MerchantId merchantId;
    private String firstName;
    private String lastName;
    private String cprNumber;
    private String bankAccountId;
}
