package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Token;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link Token#toString()} implementation.
 */
public class Token_toString_3_STest {

    @Test
    public void testToString() {
        // Arrange: create a token with known state.
        // The Token constructor in Logback is: Token(int type, String value, int start, int end)
        Token token = new Token(42, "sampleValue", 7, 13);

        // Act: obtain the string representation.
        String result = token.toString();

        // Assert: the result should not be null and must contain all the supplied fields.
        assertNotNull("Token#toString() returned null", result);
        assertThat("Token#toString() does not contain the expected type",
                result, Matchers.containsString("42"));
        assertThat("Token#toString() does not contain the expected value",
                result, Matchers.containsString("sampleValue"));
        assertThat("Token#toString() does not contain the expected start index",
                result, Matchers.containsString("7"));
        assertThat("Token#toString() does not contain the expected end index",
                result, Matchers.containsString("13"));
    }
}
