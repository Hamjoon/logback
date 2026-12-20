package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_expectNotNull_12_SBTest {

    @Test
    public void testExpectNotNull() {
        // Create a Parser instance – the concrete class is not abstract, but we can use an anonymous subclass
        // if the constructor is protected. The pattern string is irrelevant for this test.
        Parser parser = new Parser("") {
            // No additional behaviour needed.
        };

        // 1. When the token is non‑null, expectNotNull should simply return without throwing.
        Token nonNullToken = new Token('c', "someValue");
        try {
            parser.expectNotNull(nonNullToken, "anyExpected");
        } catch (Exception e) {
            fail("expectNotNull threw an exception for a non‑null token: " + e);
        }

        // 2. When the token is null, expectNotNull must throw IllegalStateException with the correct message.
        String expectedMessagePart = "All tokens consumed but was expecting XYZ";
        try {
            parser.expectNotNull(null, "XYZ");
            fail("Expected IllegalStateException was not thrown for a null token");
        } catch (IllegalStateException ise) {
            // Verify that the exception message contains the expected text.
            assertTrue("Exception message should contain the expected string",
                    ise.getMessage().contains("All tokens consumed but was expecting XYZ"));
        }
    }
}
