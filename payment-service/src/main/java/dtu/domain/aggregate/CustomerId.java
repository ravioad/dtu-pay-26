package dtu.domain.aggregate;

import java.io.Serializable;
import java.util.UUID;

import org.jmolecules.ddd.annotation.ValueObject;

import lombok.Value;

@ValueObject
@Value
public class CustomerId implements Serializable {
	private UUID uuid;

	public static CustomerId fromString(String id) {
		return new CustomerId(UUID.fromString(id));
	}

	public static CustomerId generate() {
		return new CustomerId(UUID.randomUUID());
	}

	public String toString() {
		return uuid.toString();
	}
}
