package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Tokens with identical type and value must produce the same hash code
        Token token1 = new Token(1, "sample");
        Token token2 = new Token(1, "sample");
        assertEquals("Hash codes should be equal for equal tokens", token1.hashCode(), token2.hashCode());

        // Changing the type should affect the hash code
        Token tokenDifferentType = new Token(2, "sample");
        assertNotEquals("Hash codes should differ when type differs", token1.hashCode(), tokenDifferentType.hashCode());

        // Changing the value should affect the hash code
        Token tokenDifferentValue = new Token(1, "different");
        assertNotEquals("Hash codes should differ when value differs", token1.hashCode(), tokenDifferentValue.hashCode());
    }
}
