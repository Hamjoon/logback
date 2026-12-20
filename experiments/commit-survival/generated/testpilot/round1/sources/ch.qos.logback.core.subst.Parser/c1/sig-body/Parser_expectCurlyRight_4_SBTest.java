package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Parser#expectCurlyRight(Parser.Token)}.
 */
public class Parser_expectCurlyRight_4_SBTest {

    @Test
    public void testExpectCurlyRight() throws Exception {
        Parser parser = new Parser();

        // 1. Happy path – token is a right curly brace.
        Parser.Token rightBrace = new Parser.Token(Parser.Token.Type.CURLY_RIGHT, "}");
        // should not throw any exception
        parser.expectCurlyRight(rightBrace);

        // 2. Wrong token type – expect ScanException with message "Expecting }"
        Parser.Token wrongToken = new Parser.Token(Parser.Token.Type.LITERAL, "x");
        try {
            parser.expectCurlyRight(wrongToken);
            fail("Expected ScanException because token is not a right curly brace");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }

        // 3. Null token – expect ScanException whose message mentions the expected token "}"
        try {
            parser.expectCurlyRight(null);
            fail("Expected ScanException because token is null");
        } catch (ScanException e) {
            // The exact message is produced by expectNotNull(t, "}") – it contains the expected token string.
            assertThat(e.getMessage(), Matchers.containsString("}"));
        }
    }
}
