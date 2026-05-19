package dtu.domain.dtos;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;

public record ManagerPayment(CustomerId customerId, MerchantId merchantId, Integer amount) {
    
}
