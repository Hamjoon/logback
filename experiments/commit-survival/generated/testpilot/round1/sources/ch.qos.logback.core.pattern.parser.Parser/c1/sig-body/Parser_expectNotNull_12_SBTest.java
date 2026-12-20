package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Parser_expectNotNull_12_SBTest {

    @Test
    public void testExpectNotNull() {
        // Create a Parser instance (the pattern string is irrelevant for this test)
        Parser parser = new Parser("");

        // 1) When the token is non‑null, expectNo exception is thrown.
        Parser.Token nonNullToken = Mockito.mock(Parser.Token.class);
        try {
            parser.expectNotNull(nonNullToken, "anyExpected");
        } catch (Exception e) {
            fail("Unexpected exception for a non‑null token: " + e);
        }

        // 2) When the token is null, an IllegalStateException with the correct message must be thrown.
        String expectedMessage = "All tokens consumed but was expecting EXPECTED";
        try {
            parser.expectNotNull(null, "EXPECTED");
            fail("IllegalStateException was expected but not thrown");
        } catch (IllegalStateException e) {
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
