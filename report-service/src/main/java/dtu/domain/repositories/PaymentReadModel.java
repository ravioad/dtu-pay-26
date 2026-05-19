package dtu.domain.repositories;

import dtu.domain.aggregate.CustomerId;
import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;

public record PaymentReadModel(
    CustomerId customerId,
    MerchantId merchantId,
    TokenId customerTokenId,
    Integer amount
) {
    
}
