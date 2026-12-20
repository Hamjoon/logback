package ch.qos.logback.core.pattern.parser;

import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_expectNotNull_12_STest {

    @Test
    public void testExpectNotNull() {
        // Create a Parser instance – the pattern string is irrelevant for this test.
        Parser parser = new Parser("dummy-pattern");

        // 1. Verify that a non‑null token does **not** cause an exception.
        Parser.Token goodToken = new Parser.Token(0, "value", 0, 5);
        try {
            parser.expectNotNull(goodToken, "goodToken");
        } catch (Exception e) {
            fail("expectNotNull threw an exception for a non‑null token: " + e);
        }

        // 2. Verify that a null token triggers an IllegalStateException with the expected message.
        String expectedMessagePart = "expectedToken";
        try {
            parser.expectNotNull(null, expectedMessagePart);
            fail("expectNotNull did not throw an exception for a null token");
        } catch (IllegalStateException ise) {
            // The message should contain the string we passed as the second argument.
            assertTrue("Exception message should contain the expected token description",
                    ise.getMessage().contains(expectedMessagePart));
        }
    }
}
