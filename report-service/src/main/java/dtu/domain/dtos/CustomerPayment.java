package dtu.domain.dtos;

import dtu.domain.aggregate.MerchantId;
import dtu.domain.aggregate.TokenId;

public record CustomerPayment(MerchantId merchantId, TokenId customerTokenId, Integer amount) {
    
}
