package dtu.domain.dtos;

import dtu.domain.aggregate.TokenId;

public record MerchantPayment(TokenId customerTokenId, Integer amount) {
    
}
