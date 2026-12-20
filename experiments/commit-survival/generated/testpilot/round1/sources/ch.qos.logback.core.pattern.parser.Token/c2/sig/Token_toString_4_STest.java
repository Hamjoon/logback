package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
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
        // Arrange: create a token with a known type and value
        Token token = new Token(Token.WORD, "sampleValue");

        // Act: obtain its string representation
        String tokenString = token.toString();

        // Assert: the string must contain the type and the value in the expected format
        assertThat(tokenString, Matchers.allOf(
                Matchers.containsString("type=" + token.type),
                Matchers.containsString("value='sampleValue'")
        ));

        // Additionally, ensure the representation starts with the class name and ends with a closing bracket
        assertTrue("String should start with Token[", tokenString.startsWith("Token["));
        assertTrue("String should end with ]", tokenString.endsWith("]"));
    }
}
