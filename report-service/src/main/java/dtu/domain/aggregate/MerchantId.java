package dtu.domain.aggregate;

import java.io.Serializable;
import java.util.UUID;

import org.jmolecules.ddd.annotation.ValueObject;

import lombok.Value;

@ValueObject
@Value
public class MerchantId implements Serializable {
	private UUID uuid;

	public static MerchantId fromString(String id) {
		return new MerchantId(UUID.fromString(id));
	}

	public static MerchantId generate() {
		return new MerchantId(UUID.randomUUID());
	}

	public String toString() {
		return uuid.toString();
	}
}
