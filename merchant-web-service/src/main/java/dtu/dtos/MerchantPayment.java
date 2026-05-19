package dtu.dtos;

import dtu.domain.aggregate.TokenId;

public record MerchantPayment(TokenId customerTokenId, Integer amount) {
    public SimpleMerchantPayment toSimple() {
        return new SimpleMerchantPayment(customerTokenId().toString(), amount);
    }
}
