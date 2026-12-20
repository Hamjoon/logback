package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.fail;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Parser#expectNotNull(Parser.Token, String)}.
 */
public class Parser_expectNotNull_12_STest {

    @Test
    public void testExpectNotNull() {
        // Create a Parser instance – the pattern itself is irrelevant for this test.
        Parser parser = new Parser("");

        // -----------------------------------------------------------------
        // 1) When the token is null we expect a ScanException whose message
        //    contains the supplied description.
        // -----------------------------------------------------------------
        String expectedDescription = "myToken";
        try {
            parser.expectNotNull(null, expectedDescription);
            fail("Expected ScanException to be thrown when token is null");
        } catch (ScanException e) {
            // Verify that the exception message mentions the expected description.
            assertThat(e.getMessage(), Matchers.containsString(expectedDescription));
        }

        // -----------------------------------------------------------------
        // 2) When the token is non‑null the method should simply return
        //    without throwing any exception.
        // -----------------------------------------------------------------
        Parser.Token nonNullToken = Mockito.mock(Parser.Token.class);
        // No exception should be thrown here.
        parser.expectNotNull(nonNullToken, expectedDescription);
    }
}
