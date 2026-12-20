package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link Parser#expectNotNull(Parser.Token, String)}.
 */
public class Parser_expectNotNull_3_STest {

    @Test
    public void testExpectNotNull() {
        // Arrange: a real Parser instance and a non‑null token (mocked is sufficient)
        Parser parser = new Parser();
        Parser.Token nonNullToken = Mockito.mock(Parser.Token.class);
        String expectedMessage = "must not be null";

        // Act & Assert: when the token is non‑null, no exception should be thrown
        try {
            parser.expectNotNull(nonNullToken, expectedMessage);
        } catch (Exception e) {
            fail("Unexpected exception for non‑null token: " + e);
        }

        // Act & Assert: when the token is null, a ScanException with the expected
        // message fragment should be thrown
        try {
            parser.expectNotNull(null, expectedMessage);
            fail("Expected ScanException was not thrown for null token");
        } catch (ScanException se) {
            // Verify that the exception message contains the supplied expected string
            assertThat(se.getMessage(), containsString(expectedMessage));
        }
    }
}
