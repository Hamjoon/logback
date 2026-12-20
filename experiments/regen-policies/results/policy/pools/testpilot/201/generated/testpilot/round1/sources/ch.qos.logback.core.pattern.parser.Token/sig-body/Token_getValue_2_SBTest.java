package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Token_getValue_2_SBTest {

    @Test
    public void testGetValue() {
        // Arrange: create a Token with a known value
        String expectedValue = "sampleValue";
        // The concrete type value (e.g., 0) is not relevant for getValue()
        Token token = new Token(0, expectedValue);

        // Act: retrieve the value via getValue()
        String actualValue = token.getValue();

        // Assert: the returned value matches the one supplied at construction
        assertEquals("Token#getValue() should return the value supplied to the constructor",
                     expectedValue, actualValue);
    }
}
