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
        int type = 42;
        String value = "sampleValue";
        int start = 7;
        int end = 19;
        Token token = new Token(type, value, start, end);

        // Act: obtain the string representation.
        String tokenString = token.toString();

        // Assert: the string should contain all the fields we set.
        assertThat(tokenString, Matchers.allOf(
                Matchers.containsString(Integer.toString(type)),
                Matchers.containsString(value),
                Matchers.containsString(Integer.toString(start)),
                Matchers.containsString(Integer.toString(end))
        ));
    }
}
