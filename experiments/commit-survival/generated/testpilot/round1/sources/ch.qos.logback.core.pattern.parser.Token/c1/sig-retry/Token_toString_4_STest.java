package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Token#toString()}.
 */
public class Token_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange: create a token with known fields
        int type = 0;                     // use a generic token type (any int is acceptable)
        String value = "sampleValue";
        int start = 7;
        int end = 19;

        // The available constructors do not accept start/end, so we use the
        // (int, String) constructor and then set the start/end fields directly.
        Token token = new Token(type, value);
        // start and end are package‑private in the current Logback version,
        // therefore they can be accessed directly from this test class
        token.start = start;
        token.end = end;

        // Act: obtain the string representation
        String tokenString = token.toString();

        // Assert: the string is non‑null and contains the supplied field values
        assertNotNull("Token#toString() should not return null", tokenString);
        assertThat(tokenString,
                Matchers.allOf(
                        Matchers.containsString(value),
                        Matchers.containsString(String.valueOf(start)),
                        Matchers.containsString(String.valueOf(end))
                ));
    }
}
