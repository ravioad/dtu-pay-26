package dtu.domain.aggregate;

import java.io.Serializable;
import java.util.UUID;

import org.jmolecules.ddd.annotation.ValueObject;

import lombok.Value;

@ValueObject
@Value
public class PaymentId implements Serializable {
    private UUID uuid;

    public static PaymentId fromString(String id) {
        return new PaymentId(UUID.fromString(id));
    }

    public static PaymentId generate() {
        return new PaymentId(UUID.randomUUID());
    }

    public String toString() {
        return uuid.toString();
    }
}
