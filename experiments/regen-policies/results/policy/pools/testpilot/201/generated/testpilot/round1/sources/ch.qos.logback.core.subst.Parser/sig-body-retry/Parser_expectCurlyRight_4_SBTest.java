package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class Parser_expectCurlyRight_4_SBTest {

    @Test
    public void testExpectCurlyRight() {
        // The Parser constructor expects a List<Token>. An empty list is sufficient for this test.
        Parser parser = new Parser(Collections.emptyList());

        // 1. Token with the correct type – should pass without exception
        Token goodToken = new Token(Token.Type.CURLY_RIGHT, "}");
        try {
            parser.expectCurlyRight(goodToken);
        } catch (Exception e) {
            fail("Did not expect an exception for a correct token, but got: " + e);
        }

        // 2. Token with an incorrect type – should throw ScanException with the exact message
        Token badToken = new Token(Token.Type.LITERAL, "x");
        try {
            parser.expectCurlyRight(badToken);
            fail("Expected ScanException to be thrown for a token that is not a right curly brace");
        } catch (ScanException e) {
            assertEquals("Expecting }", e.getMessage());
        }
    }
}
