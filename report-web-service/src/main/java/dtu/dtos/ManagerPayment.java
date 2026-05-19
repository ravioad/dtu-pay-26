package dtu.dtos;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;

public record ManagerPayment(CustomerId customerId, MerchantId merchantId, Integer amount) {
    public SimpleManagerPayment toSimple() {
        return new SimpleManagerPayment(
            customerId.toString(),
            merchantId.toString(),
            amount
        );
    }
}
