package ch.qos.logback.core.subst;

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
        // The Token constructor in Logback is: Token(Type type, String value)
        Token token = new Token(Token.Type.LITERAL, "sampleValue");
        token.setStart(7);
        token.setEnd(13);

        // Act: obtain the string representation.
        String result = token.toString();

        // Assert: the result should not be null and must contain all the supplied fields.
        assertNotNull("Token#toString() returned null", result);
        assertThat("Token#toString() does not contain the expected type",
                result, Matchers.containsString("LITERAL"));
        assertThat("Token#toString() does not contain the expected value",
                result, Matchers.containsString("sampleValue"));
        assertThat("Token#toString() does not contain the expected start index",
                result, Matchers.containsString("7"));
        assertThat("Token#toString() does not contain the expected end index",
                result, Matchers.containsString("13"));
    }
}
