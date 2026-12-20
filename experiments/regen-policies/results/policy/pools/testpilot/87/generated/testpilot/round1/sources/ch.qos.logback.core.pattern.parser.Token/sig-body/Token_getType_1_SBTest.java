package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getType_1_SBTest {

    @Test
    public void testGetType() {
        // Arrange: create a Token with a known type value
        int expectedType = 42;
        Token token = new Token(expectedType, "dummy");

        // Act: retrieve the type via getType()
        int actualType = token.getType();

        // Assert: the returned type should match the one supplied at construction
        assertEquals("Token#getType() should return the type set in the constructor",
                     expectedType, actualType);
    }
}
