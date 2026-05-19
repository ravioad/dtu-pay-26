package dtu.dtos;

import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;

public record CustomerPayment(MerchantId merchantId, TokenId customerTokenId, Integer amount) {
    public SimpleCustomerPayment toSimple() {
        return new SimpleCustomerPayment(merchantId().toString(), customerTokenId().toString(), amount);
    }
}
