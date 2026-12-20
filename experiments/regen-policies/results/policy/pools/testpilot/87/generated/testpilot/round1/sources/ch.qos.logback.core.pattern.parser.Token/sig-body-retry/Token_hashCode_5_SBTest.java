package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Token with non‑null value
        Token token1 = new Token(5, "abc");
        int expected1 = 5;
        expected1 = 29 * expected1 + "abc".hashCode();
        assertEquals("Hash code with non‑null value is incorrect", expected1, token1.hashCode());

        // Token with null value – cast null to String to disambiguate the constructor
        Token token2 = new Token(7, (String) null);
        int expected2 = 7;
        expected2 = 29 * expected2 + 0;
        assertEquals("Hash code with null value is incorrect", expected2, token2.hashCode());

        // Consistency: two equal tokens must have the same hash code
        Token token3 = new Token(5, "abc");
        assertEquals("Equal tokens should have identical hash codes", token1.hashCode(), token3.hashCode());
    }
}
