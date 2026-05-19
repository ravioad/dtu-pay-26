package dtu.domain.aggregate;

import java.io.Serializable;
import java.util.UUID;

import org.jmolecules.ddd.annotation.ValueObject;

import lombok.Value;

@ValueObject
@Value
public class TokenId implements Serializable {
    private UUID uuid;

    public static TokenId fromString(String id) {
        return new TokenId(UUID.fromString(id));
    }

    public static TokenId generate() {
        return new TokenId(UUID.randomUUID());
    }
    
    public String toString() {
        return uuid.toString();
    }
}
