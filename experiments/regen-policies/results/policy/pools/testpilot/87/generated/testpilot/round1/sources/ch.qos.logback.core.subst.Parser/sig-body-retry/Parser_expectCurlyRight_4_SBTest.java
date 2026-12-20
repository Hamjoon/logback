package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link Parser#expectCurlyRight(Parser.Token)}.
 */
public class Parser_expectCurlyRight_4_SBTest {

    @Test
    public void testExpectCurlyRight() {
        // Parser requires a list of tokens; an empty list is sufficient for this test.
        List<Parser.Token> tokenList = new ArrayList<>();
        Parser parser = new Parser(tokenList);

        // 1. Null token – should raise a ScanException with the expected message.
        try {
            parser.expectCurlyRight(null);
            fail("Expected ScanException when token is null");
        } catch (ScanException e) {
            assertThat(e.getMessage(), Matchers.containsString("Expecting }"));
        }

        // 2. Token of the wrong type – also should raise a ScanException.
        Parser.Token wrongToken = new Parser.Token(
                Parser.Token.Type.CURLY_LEFT, // not a right curly brace
                "{",
                0,
                1);
        try {
            parser.expectCurlyRight(wrongToken);
            fail("Expected ScanException when token type is not CURLY_RIGHT");
        } catch (ScanException e) {
            assertThat(e.getMessage(), Matchers.equalTo("Expecting }"));
        }

        // 3. Correct token – no exception should be thrown.
        Parser.Token rightToken = new Parser.Token(
                Parser.Token.Type.CURLY_RIGHT,
                "}",
                0,
                1);
        try {
            parser.expectCurlyRight(rightToken);
            // success – nothing to assert, just ensure no exception is thrown
        } catch (ScanException e) {
            fail("Did not expect ScanException for a correct CURLY_RIGHT token: " + e.getMessage());
        }
    }
}
