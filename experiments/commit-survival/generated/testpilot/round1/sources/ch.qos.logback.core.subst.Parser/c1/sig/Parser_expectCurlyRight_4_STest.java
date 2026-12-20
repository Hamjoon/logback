package ch.qos.logback.core.subst;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Parser#expectCurlyRight(Parser.Token)}.
 */
public class Parser_expectCurlyRight_4_STest {

    @Test
    public void testExpectCurlyRight() {
        // Arrange: a Parser instance (the pattern is irrelevant for this test)
        Parser parser = new Parser("");

        // Create a mock Token that does NOT represent a right curly brace.
        // The default value of the 'type' field in the mock will be 0,
        // which is different from the internal constant for RIGHT_CURLY.
        Parser.Token token = Mockito.mock(Parser.Token.class);

        // Act & Assert: expect a ScanException because the token is not a right curly.
        try {
            parser.expectCurlyRight(token);
            fail("Expected ScanException to be thrown because token is not a right curly brace");
        } catch (ScanException e) {
            // Verify that the exception message mentions the expected character.
            assertThat(e.getMessage(), Matchers.containsString("Expected"));
            assertThat(e.getMessage(), Matchers.containsString("}"));
        }
    }
}
