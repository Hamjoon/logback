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
        // Arrange – a parser instance and two tokens (right curly and something else)
        Parser parser = new Parser();

        // Token that represents a right curly brace '}'
        Parser.Token rightCurly = Mockito.mock(Parser.Token.class);
        Mockito.when(rightCurly.getType()).thenReturn(Parser.RIGHT_CURLY);
        // (optional) give it a readable description – some implementations use getValue()
        Mockito.when(rightCurly.getValue()).thenReturn("}");

        // Token that does NOT represent a right curly brace
        Parser.Token notRightCurly = Mockito.mock(Parser.Token.class);
        Mockito.when(notRightCurly.getType()).thenReturn(Parser.LEFT_CURLY);
        Mockito.when(notRightCurly.getValue()).thenReturn("{");

        // Act & Assert – the correct token must NOT raise an exception
        try {
            parser.expectCurlyRight(rightCurly);
        } catch (ScanException se) {
            fail("Did not expect a ScanException for a right curly token, but got: " + se.getMessage());
        }

        // Act & Assert – an incorrect token must raise a ScanException
        try {
            parser.expectCurlyRight(notRightCurly);
            fail("Expected a ScanException because the token is not a right curly brace");
        } catch (ScanException se) {
            // Verify that the exception message mentions the expected character
            assertThat(se.getMessage(), Matchers.containsString("}"));
        }
    }
}
