package ch.qos.logback.core.subst;

import ch.qos.logback.core.subst.Parser;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Parser_expectNotNull_3_STest {

    @Test
    public void testExpectNotNull() {
        // Arrange
        Parser parser = new Parser();
        Parser.Token nonNullToken = Mockito.mock(Parser.Token.class);
        String expectedName = "myToken";

        // Act & Assert – non‑null token should pass without exception
        parser.expectNotNull(nonNullToken, expectedName);

        // Act & Assert – null token should cause ScanException with the expected message fragment
        try {
            parser.expectNotNull(null, expectedName);
            fail("Expected ScanException to be thrown when token is null");
        } catch (ScanException e) {
            // Verify that the exception message contains the expected token name
            assertThat(e.getMessage(), Matchers.containsString(expectedName));
        }
    }
}
