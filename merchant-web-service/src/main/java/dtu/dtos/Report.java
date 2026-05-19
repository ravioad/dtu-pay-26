package dtu.dtos;

import java.util.List;

public record Report<T>(List<T> payments, Integer totalAmount, Integer numberOfPayments) {
    
}
