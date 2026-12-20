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
        Token.Type type = Token.Type.LITERAL;   // any valid enum constant
        String value = "sampleValue";

        Token token = new Token(type, value);

        // Act: obtain the string representation.
        String tokenString = token.toString();

        // Assert: the string should contain the type name and the value we set.
        assertThat(tokenString, Matchers.allOf(
                Matchers.containsString(type.name()),
                Matchers.containsString(value)
        ));
    }
}
