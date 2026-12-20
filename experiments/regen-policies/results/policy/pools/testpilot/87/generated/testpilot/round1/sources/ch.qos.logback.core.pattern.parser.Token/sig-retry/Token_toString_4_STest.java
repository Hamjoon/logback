package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Token#toString()} implementation.
 */
public class Token_toString_4_STest {

    @Test
    public void testToString() {
        // Arrange: create a token with a known type (UNKNOWN) and a known value.
        int expectedType = Token.UNKNOWN;               // the type that Token#toString() will render as "UNKNOWN"
        String expectedValue = "sampleValue";
        Token token = new Token(expectedType, expectedValue);

        // Act: obtain the string representation.
        String result = token.toString();

        // Assert: the result should not be null and must contain both the type name and the value.
        assertNotNull("Token#toString() returned null", result);
        assertThat("Token#toString() does not contain expected information",
                result,
                Matchers.allOf(
                        Matchers.containsString("UNKNOWN"),
                        Matchers.containsString(expectedValue)
                ));
    }
}
