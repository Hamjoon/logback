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
        // Arrange
        Parser parser = new Parser();

        // A non‑null token should pass without exception.
        Parser.Token nonNullToken = Mockito.mock(Parser.Token.class);
        parser.expectNotNull(nonNullToken, "should not matter");

        // Act & Assert – a null token must cause a ScanException whose message contains the
        // expected description string.
        String expectedMessage = "my expected description";
        try {
            parser.expectNotNull(null, expectedMessage);
            fail("Expected ScanException to be thrown when token is null");
        } catch (ScanException e) {
            // Verify that the exception message mentions the expected description.
            assertThat(e.getMessage(), containsString(expectedMessage));
        }
    }
}
