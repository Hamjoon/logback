package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Parser;
import ch.qos.logback.core.pattern.parser.Token;
import ch.qos.logback.core.pattern.parser.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Parser#expectNotNull(Token, String)}.
 */
public class Parser_expectNotNull_12_SBTest {

    @Test
    public void testExpectNotNull() throws ScanException {
        // Create a Parser instance – the pattern itself is irrelevant for this test.
        Parser parser = new Parser("");

        // 1. When the token is non‑null the method should simply return without throwing.
        Token nonNullToken = Mockito.mock(Token.class);
        // No exception expected
        parser.expectNotNull(nonNullToken, "anyExpectedToken");

        // 2. When the token is null the method must throw IllegalStateException
        //    with a message that contains the supplied expected description.
        String expectedDescription = "myExpectedToken";
        try {
            parser.expectNotNull(null, expectedDescription);
            fail("Expected IllegalStateException to be thrown when token is null");
        } catch (IllegalStateException e) {
            // Verify that the exception message mentions the expected description.
            assertThat(e.getMessage(), Matchers.containsString(expectedDescription));
        }
    }
}
