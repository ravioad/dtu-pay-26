package dtu.domain.aggregate;

import java.io.Serializable;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

import lombok.Getter;

@Entity
@Getter
public class Token implements Serializable {
    @Identity
    private final TokenId tokenId;
    private boolean used;

    public Token(TokenId tokenId, boolean used) {
        this.tokenId = tokenId;
        this.used = used;
    }

    public void markAsUsed() {
        this.used = true;
    }
}
