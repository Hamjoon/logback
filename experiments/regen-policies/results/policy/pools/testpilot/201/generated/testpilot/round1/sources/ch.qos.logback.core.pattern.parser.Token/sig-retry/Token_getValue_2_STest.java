package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Token#getValue()}.
 */
public class Token_getValue_2_STest {

    @Test
    public void testGetValue() {
        // Normal, non‑null value
        Token token = new Token(42, "testValue");
        token.setStart(0);
        token.setEnd(9);
        assertThat("The value returned should match the one supplied to the constructor",
                token.getValue(), Matchers.is("testValue"));

        // Null value handling
        Token nullToken = new Token(0, (String) null);
        nullToken.setStart(0);
        nullToken.setEnd(0);
        assertNull("When the token is constructed with a null value, getValue() should return null",
                nullToken.getValue());
    }
}
