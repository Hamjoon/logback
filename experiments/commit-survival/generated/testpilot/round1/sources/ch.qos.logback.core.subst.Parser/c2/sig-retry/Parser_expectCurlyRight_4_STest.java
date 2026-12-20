package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link Parser#expectCurlyRight(Token)}.
 */
public class Parser_expectCurlyRight_4_STest {

    @Test
    public void testExpectCurlyRight() {
        // -------------------------------------------------------------
        // Arrange
        // -------------------------------------------------------------
        // The Parser constructor in the current Logback version expects a
        // List<Token>.  An empty list is sufficient for this test because we
        // are calling the validation method directly.
        List<Token> emptyTokenList = Collections.emptyList();
        Parser parser = new Parser(emptyTokenList);

        // Token that represents the right curly brace '}'
        Token rightCurly = new Token(Parser.CURLY_RIGHT, "}");
        // Token that does NOT represent the right curly brace
        Token notRightCurly = new Token(Parser.LITERAL, "x");

        // -------------------------------------------------------------
        // Act & Assert
        // -------------------------------------------------------------

        // 1. The method must accept a correct token without throwing.
        try {
            parser.expectCurlyRight(rightCurly);
        } catch (ScanException e) {
            fail("expectCurlyRight threw an exception for a valid right‑curly token: " + e.getMessage());
        }

        // 2. The method must reject an incorrect token by throwing ScanException.
        try {
            parser.expectCurlyRight(notRightCurly);
            fail("expectCurlyRight did not throw ScanException for an invalid token");
        } catch (ScanException e) {
            // Verify that the exception message mentions the expected character.
            assertThat(e.getMessage(), Matchers.containsString("'}'"));
        }
    }
}
