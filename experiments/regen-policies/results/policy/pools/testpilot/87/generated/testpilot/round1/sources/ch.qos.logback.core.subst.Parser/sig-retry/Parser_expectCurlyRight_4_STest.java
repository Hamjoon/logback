package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collections;

/**
 * Tests for {@link Parser#expectCurlyRight(Parser.Token)}.
 */
public class Parser_expectCurlyRight_4_STest {

    @Test
    public void testExpectCurlyRight() throws Exception {
        // Create a Parser instance (no tokens needed for this test)
        Parser parser = new Parser(Collections.emptyList());

        // --------------------------------------------------------------------
        // 1) Positive case – token is a right curly brace, no exception expected.
        // --------------------------------------------------------------------
        Parser.Token rightCurly = new Parser.Token(Parser.Token.RIGHT_CURLY, "}");
        // The method should simply return without throwing.
        parser.expectCurlyRight(rightCurly);

        // --------------------------------------------------------------------
        // 2) Negative case – token is NOT a right curly brace, ScanException expected.
        // --------------------------------------------------------------------
        Parser.Token notCurly = new Parser.Token(Parser.Token.LITERAL, "not-a-curly");
        try {
            parser.expectCurlyRight(notCurly);
            fail("Expected ScanException because token is not a right curly brace");
        } catch (ScanException e) {
            // Verify that the exception message mentions the expected '}' character.
            assertThat(e.getMessage(), Matchers.containsString("'}'"));
        }
    }
}
