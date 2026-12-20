package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /** Helper to extract token types for easier assertions */
    private List<Integer> tokenTypes(List<Token> tokens) {
        List<Integer> types = new ArrayList<>();
        for (Token t : tokens) {
            types.add(t.getType());
        }
        return types;
    }

    /** Helper to extract token values (null for tokens without a value) */
    private List<String> tokenValues(List<Token> tokens) {
        List<String> values = new ArrayList<>();
        for (Token t : tokens) {
            values.add(t.getValue());
        }
        return values;
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNullPattern() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsEmptyPattern() {
        new TokenStream("");
    }

    @Test
    public void literalOnlyProducesSingleLiteralToken() throws ScanException {
        TokenStream ts = new TokenStream("abc");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("abc", t.getValue());
    }

    @Test
    public void escapedPercentIsTreatedAsLiteral() throws ScanException {
        TokenStream ts = new TokenStream("a\\%b");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("a%b", t.getValue());
    }

    @Test
    public void escapedParenthesesAndBraceAreLiterals() throws ScanException {
        TokenStream ts = new TokenStream("a\\(b\\)c\\{d\\}");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("a(b)c{d}", t.getValue());
    }

    @Test
    public void simplePercentAndKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%d");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT_TOKEN, SIMPLE_KEYWORD("d")
        assertEquals(2, tokens.size());
        assertEquals(Integer.valueOf(Token.PERCENT_TOKEN), tokenTypes(tokens).get(0));
        assertEquals(Integer.valueOf(Token.SIMPLE_KEYWORD), tokenTypes(tokens).get(1));
        assertNull(tokenValues(tokens).get(0)); // PERCENT_TOKEN has no value
        assertEquals("d", tokenValues(tokens).get(1));
    }

    @Test
    public void compositeKeywordWithOpeningParenthesis() throws ScanException {
        TokenStream ts = new TokenStream("%caller(");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT_TOKEN, COMPOSITE_KEYWORD("caller")
        assertEquals(2, tokens.size());
        assertEquals(Integer.valueOf(Token.PERCENT_TOKEN), tokenTypes(tokens).get(0));
        assertEquals(Integer.valueOf(Token.COMPOSITE_KEYWORD), tokenTypes(tokens).get(1));
        assertNull(tokenValues(tokens).get(0));
        assertEquals("caller", tokenValues(tokens).get(1));
    }

    @Test
    public void rightParenthesisIsReturnedAsSeparateToken() throws ScanException {
        TokenStream ts = new TokenStream("abc)def");
        List<Token> tokens = ts.tokenize();

        // Expected: LITERAL("abc"), RIGHT_PARENTHESIS, LITERAL("def")
        assertEquals(3, tokens.size());
        assertEquals(Integer.valueOf(Token.LITERAL), tokenTypes(tokens).get(0));
        assertEquals(Integer.valueOf(Token.RIGHT_PARENTHESIS_TOKEN), tokenTypes(tokens).get(1));
        assertEquals(Integer.valueOf(Token.LITERAL), tokenTypes(tokens).get(2));

        assertEquals("abc", tokenValues(tokens).get(0));
        assertNull(tokenValues(tokens).get(1)); // RIGHT_PARENTHESIS token has no value
        assertEquals("def", tokenValues(tokens).get(2));
    }

    @Test
    public void unexpectedEndAfterPercentThrowsScanException() {
        TokenStream ts = new TokenStream("%");
        try {
            ts.tokenize();
            fail("Expected ScanException due to unexpected end of pattern");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        } catch (Exception e) {
            fail("Expected ScanException, got: " + e);
        }
    }

    @Test
    public void unexpectedEndInsideOptionThrowsScanException() {
        TokenStream ts = new TokenStream("%msg{");
        try {
            ts.tokenize();
            fail("Expected ScanException due to unexpected end inside option");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        } catch (Exception e) {
            fail("Expected ScanException, got: " + e);
        }
    }

    @Test
    public void formatModifierFollowedByKeywordAndLiteral() throws ScanException {
        // Pattern: "%-5level someText"
        TokenStream ts = new TokenStream("%-5level someText");
        List<Token> tokens = ts.tokenize();

        // Expected sequence:
        // PERCENT_TOKEN
        // FORMAT_MODIFIER token with value "-5"
        // SIMPLE_KEYWORD token with value "level"
        // LITERAL token with value " someText"
        assertEquals(4, tokens.size());

        assertEquals(Integer.valueOf(Token.PERCENT_TOKEN), tokenTypes(tokens).get(0));
        assertEquals(Integer.valueOf(Token.FORMAT_MODIFIER), tokenTypes(tokens).get(1));
        assertEquals(Integer.valueOf(Token.SIMPLE_KEYWORD), tokenTypes(tokens).get(2));
        assertEquals(Integer.valueOf(Token.LITERAL), tokenTypes(tokens).get(3));

        assertNull(tokenValues(tokens).get(0));
        assertEquals("-5", tokenValues(tokens).get(1));
        assertEquals("level", tokenValues(tokens).get(2));
        assertEquals(" someText", tokenValues(tokens).get(3));
    }

    @Test
    public void escapedPercentInsideKeywordLiteralTransition() throws ScanException {
        // Pattern: "%msg\\%more"
        TokenStream ts = new TokenStream("%msg\\%more");
        List<Token> tokens = ts.tokenize();

        // Expected:
        // PERCENT_TOKEN
        // SIMPLE_KEYWORD("msg")
        // LITERAL("%more")
        assertEquals(3, tokens.size());

        assertEquals(Integer.valueOf(Token.PERCENT_TOKEN), tokenTypes(tokens).get(0));
        assertEquals(Integer.valueOf(Token.SIMPLE_KEYWORD), tokenTypes(tokens).get(1));
        assertEquals(Integer.valueOf(Token.LITERAL), tokenTypes(tokens).get(2));

        assertNull(tokenValues(tokens).get(0));
        assertEquals("msg", tokenValues(tokens).get(1));
        assertEquals("%more", tokenValues(tokens).get(2));
    }
}
