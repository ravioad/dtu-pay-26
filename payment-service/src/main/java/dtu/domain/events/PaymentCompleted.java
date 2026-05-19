package dtu.domain.events;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Value;
import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.PaymentId;

@Value
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class PaymentCompleted extends PaymentEvent {
    private PaymentId paymentId;
    private CustomerId customerId;
    private MerchantId merchantId;
    private Integer amount;
    private String customerBankAccountId;
    private String merchantBankAccountId;
}
