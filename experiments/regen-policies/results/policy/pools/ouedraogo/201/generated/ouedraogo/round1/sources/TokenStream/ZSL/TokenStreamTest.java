package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TokenStreamTest {

    // ----------------------------------------------------------------------
    // Helper utilities
    // ----------------------------------------------------------------------
    private static TokenStream newStream(String pattern) {
        return new TokenStream(pattern);
    }

    private static List<Token> tokenize(String pattern) throws ScanException {
        return newStream(pattern).tokenize();
    }

    private static void assertToken(int index, List<Token> tokens, int expectedType, String expectedValue) {
        assertThat("Token count", tokens, hasSize(greaterThanOrEqualTo(index + 1)));
        Token token = tokens.get(index);
        assertEquals("Token type at index " + index, expectedType, token.getType());
        if (expectedValue != null) {
            assertEquals("Token value at index " + index, expectedValue, token.getValue());
        }
    }

    // ----------------------------------------------------------------------
    // Constructor validation
    // ----------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNullPattern() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsEmptyPattern() {
        new TokenStream("");
    }

    // ----------------------------------------------------------------------
    // Literal handling
    // ----------------------------------------------------------------------
    @Test
    public void literalOnlyProducesSingleLiteralToken() throws Exception {
        List<Token> tokens = tokenize("HelloWorld");
        assertThat(tokens, hasSize(1));
        assertToken(0, tokens, Token.LITERAL, "HelloWorld");
    }

    @Test
    public void escapedPercentIsPartOfLiteral() throws Exception {
        List<Token> tokens = tokenize("Hello\\%World");
        assertThat(tokens, hasSize(1));
        assertToken(0, tokens, Token.LITERAL, "Hello%World");
    }

    // ----------------------------------------------------------------------
    // Percent handling and format modifiers
    // ----------------------------------------------------------------------
    @Test
    public void simplePercentFollowedByKeyword() throws Exception {
        List<Token> tokens = tokenize("%msg");
        assertThat(tokens, hasSize(2));
        assertToken(0, tokens, Token.PERCENT_TOKEN, null);
        assertToken(1, tokens, Token.SIMPLE_KEYWORD, "msg");
    }

    @Test
    public void percentWithNumericFormatModifier() throws Exception {
        List<Token> tokens = tokenize("%5d");
        assertThat(tokens, hasSize(3));
        assertToken(0, tokens, Token.PERCENT_TOKEN, null);
        assertToken(1, tokens, Token.FORMAT_MODIFIER, "5");
        assertToken(2, tokens, Token.SIMPLE_KEYWORD, "d");
    }

    @Test
    public void compositeKeywordWithParenthesesAndRightParenthesis() throws Exception {
        // pattern: %c(%d)
        List<Token> tokens = tokenize("%c(%d)");
        assertThat(tokens, hasSize(5));

        // % token
        assertToken(0, tokens, Token.PERCENT_TOKEN, null);
        // composite keyword token for "c"
        assertToken(1, tokens, Token.COMPOSITE_KEYWORD, "c");
        // % token for inner keyword
        assertToken(2, tokens, Token.PERCENT_TOKEN, null);
        // simple keyword token for "d"
        assertToken(3, tokens, Token.SIMPLE_KEYWORD, "d");
        // right parenthesis token
        assertToken(4, tokens, Token.RIGHT_PARENTHESIS_TOKEN, null);
    }

    // ----------------------------------------------------------------------
    // Option handling (trigger only – actual option parsing is delegated)
    // ----------------------------------------------------------------------
    @Test
    public void optionStateIsEnteredAfterKeywordWhenBraceIsPresent() throws Exception {
        List<Token> tokens = tokenize("%msg{key1=value1}");
        // At minimum we must have the percent token and the keyword token
        assertThat(tokens, hasSize(greaterThanOrEqualTo(2)));
        assertToken(0, tokens, Token.PERCENT_TOKEN, null);
        assertToken(1, tokens, Token.SIMPLE_KEYWORD, "msg");
        // The rest of the tokens are produced by OptionTokenizer – we only verify that no exception was thrown
    }

    // ----------------------------------------------------------------------
    // Escape handling inside keyword state
    // ----------------------------------------------------------------------
    @Test
    public void escapedPercentInsideKeywordTransitionsToLiteral() throws Exception {
        // pattern: %abc\%def
        List<Token> tokens = tokenize("%abc\\%def");
        assertThat(tokens, hasSize(3));

        // % token
        assertToken(0, tokens, Token.PERCENT_TOKEN, null);
        // keyword "abc"
        assertToken(1, tokens, Token.SIMPLE_KEYWORD, "abc");
        // literal "%def"
        assertToken(2, tokens, Token.LITERAL, "%def");
    }

    // ----------------------------------------------------------------------
    // Unexpected end of pattern handling
    // ----------------------------------------------------------------------
    @Test
    public void unexpectedEndAfterPercentThrowsScanException() {
        try {
            tokenize("%");
            fail("Expected ScanException due to unexpected end after percent");
        } catch (ScanException e) {
            assertThat(e.getMessage(), containsString("Unexpected end of pattern string"));
        } catch (Exception e) {
            fail("Expected ScanException but got: " + e);
        }
    }

    @Test
    public void unexpectedEndInOptionStateThrowsScanException() {
        try {
            tokenize("%msg{");
            fail("Expected ScanException due to unexpected end in option state");
        } catch (ScanException e) {
            assertThat(e.getMessage(), containsString("Unexpected end of pattern string"));
        } catch (Exception e) {
            fail("Expected ScanException but got: " + e);
        }
    }

    // ----------------------------------------------------------------------
    // Direct tests of internal helper methods via reflection (optional)
    // ----------------------------------------------------------------------
    // The public API already covers all internal paths; additional reflection
    // tests are unnecessary for the required coverage.

}
