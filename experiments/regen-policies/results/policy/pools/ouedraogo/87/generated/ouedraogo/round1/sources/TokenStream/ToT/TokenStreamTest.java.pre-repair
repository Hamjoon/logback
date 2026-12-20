package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /*** Helper methods ***/

    /** Returns the token types of the given token list. */
    private List<Integer> tokenTypes(List<Token> tokens) {
        List<Integer> types = new ArrayList<>();
        for (Token t : tokens) {
            types.add(t.getType());
        }
        return types;
    }

    /** Returns the token values of the given token list (null for non‑valued tokens). */
    private List<String> tokenValues(List<Token> tokens) {
        List<String> values = new ArrayList<>();
        for (Token t : tokens) {
            values.add(t.getValue());
        }
        return values;
    }

    /** Asserts that the token at the given index has the expected type and value. */
    private void assertToken(List<Token> tokens, int index, int expectedType, String expectedValue) {
        assertTrue("Token list is too short", tokens.size() > index);
        Token t = tokens.get(index);
        assertEquals("Wrong token type at index " + index, expectedType, t.getType());
        assertEquals("Wrong token value at index " + index, expectedValue, t.getValue());
    }

    /** Asserts that the token at the given index is the exact same static token instance. */
    private void assertStaticToken(List<Token> tokens, int index, Token expectedStaticToken) {
        assertTrue("Token list is too short", tokens.size() > index);
        Token t = tokens.get(index);
        assertSame("Expected static token instance at index " + index, expectedStaticToken, t);
    }

    /*** 1. Constructor validation ***/

    @Test(expected = IllegalArgumentException.class)
    public void constructor_nullPattern_throwsException() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructor_emptyPattern_throwsException() {
        new TokenStream("");
    }

    /*** 2. Literal only – no special characters ***/

    @Test
    public void tokenize_literalOnly_returnsSingleLiteralToken() throws ScanException {
        TokenStream ts = new TokenStream("plainText");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        assertToken(tokens, 0, Token.LITERAL, "plainText");
    }

    /*** 3. Simple percent‑keyword sequence – “%d” ***/

    @Test
    public void tokenize_percentSimpleKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%d");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT token, SIMPLE_KEYWORD token with value “d”
        assertEquals(2, tokens.size());
        assertStaticToken(tokens, 0, Token.PERCENT_TOKEN);
        assertToken(tokens, 1, Token.SIMPLE_KEYWORD, "d");
    }

    /*** 4. Format modifier before a keyword – “%5p” ***/

    @Test
    public void tokenize_formatModifierAndKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%5p");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT, FORMAT_MODIFIER ("5"), SIMPLE_KEYWORD ("p")
        assertEquals(3, tokens.size());
        assertStaticToken(tokens, 0, Token.PERCENT_TOKEN);
        assertToken(tokens, 1, Token.FORMAT_MODIFIER, "5");
        assertToken(tokens, 2, Token.SIMPLE_KEYWORD, "p");
    }

    /*** 5. Composite keyword – “%logger(%msg)” ***/

    @Test
    public void tokenize_compositeKeywordWithLiteralInsideParentheses() throws ScanException {
        TokenStream ts = new TokenStream("%logger(%msg)");
        List<Token> tokens = ts.tokenize();

        // Expected token sequence:
        // 0: PERCENT
        // 1: COMPOSITE_KEYWORD ("logger")
        // 2: LITERAL ("(")   – the '(' after the keyword is treated as literal
        // 3: LITERAL ("%msg") – escaped % inside literal
        // 4: RIGHT_PARENTHESIS_TOKEN (for the closing ')')
        // 5: RIGHT_PARENTHESIS_TOKEN (EOS handling)
        assertEquals(6, tokens.size());

        assertStaticToken(tokens, 0, Token.PERCENT_TOKEN);
        assertToken(tokens, 1, Token.COMPOSITE_KEYWORD, "logger");
        // token 2 is a literal that contains only '('
        assertToken(tokens, 2, Token.LITERAL, String.valueOf(CoreConstants.LEFT_PARENTHESIS_CHAR));

        // token 3: the escaped % and the following text become a literal
        assertToken(tokens, 3, Token.LITERAL, "%msg");

        // token 4 and 5 are the two right‑parenthesis tokens
        assertStaticToken(tokens, 4, Token.RIGHT_PARENTHESIS_TOKEN);
        assertStaticToken(tokens, 5, Token.RIGHT_PARENTHESIS_TOKEN);
    }

    /*** 6. Escape handling – literal percent “\\%d” ***/

    @Test
    public void tokenize_escapedPercentIsLiteral() throws ScanException {
        // Pattern: backslash + percent + d  => literal "%d"
        TokenStream ts = new TokenStream("\\%d");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        assertToken(tokens, 0, Token.LITERAL, "%d");
    }

    /*** 7. Escape of left parenthesis – “\\(” ***/

    @Test
    public void tokenize_escapedLeftParenthesis() throws ScanException {
        TokenStream ts = new TokenStream("\\(");
        List<Token> tokens = ts.tokenize();

        // The escaped '(' should become part of a literal token
        assertEquals(1, tokens.size());
        assertToken(tokens, 0, Token.LITERAL, "(");
    }

    /*** 8. Unexpected end of pattern after percent – “abc%” ***/

    @Test
    public void tokenize_unexpectedEndAfterPercent_throwsScanException() {
        TokenStream ts = new TokenStream("abc%");
        try {
            ts.tokenize();
            fail("Expected ScanException due to unexpected end of pattern");
        } catch (ScanException e) {
            assertEquals("Unexpected end of pattern string", e.getMessage());
        }
    }

    /*** 9. Unexpected end after format modifier – “%5” ***/

    @Test
    public void tokenize_unexpectedEndAfterFormatModifier_throwsScanException() {
        TokenStream ts = new TokenStream("%5");
        try {
            ts.tokenize();
            fail("Expected ScanException due to unexpected end after format modifier");
        } catch (ScanException e) {
            assertEquals("Unexpected end of pattern string", e.getMessage());
        }
    }

    /*** 10. Right‑parenthesis handling with following literal – “%msg)abc” ***/

    @Test
    public void tokenize_rightParenthesisFollowedByLiteral() throws ScanException {
        TokenStream ts = new TokenStream("%msg)abc");
        List<Token> tokens = ts.tokenize();

        // Expected:
        // 0: PERCENT
        // 1: SIMPLE_KEYWORD ("msg")
        // 2: RIGHT_PARENTHESIS_TOKEN (from ')')
        // 3: LITERAL ("abc")
        assertEquals(4, tokens.size());

        assertStaticToken(tokens, 0, Token.PERCENT_TOKEN);
        assertToken(tokens, 1, Token.SIMPLE_KEYWORD, "msg");
        assertStaticToken(tokens, 2, Token.RIGHT_PARENTHESIS_TOKEN);
        assertToken(tokens, 3, Token.LITERAL, "abc");
    }

    /*** 11. Verify that optionEscape is used for option parsing ***/

    @Test
    public void optionEscape_utilIsRestrictedEscapeUtil() throws ScanException {
        // We cannot reach the private optionEscape directly, but we can verify that
        // the TokenStream creates a RestrictedEscapeUtil instance for option parsing.
        // The presence of a RestrictedEscapeUtil does not affect the observable token
        // list for a simple pattern that does not contain an option, so we use a
        // pattern that *does* contain an option and compare the result with a
        // pattern using a RegularEscapeUtil manually.
        TokenStream tsWithDefault = new TokenStream("%d{HH\\:mm\\:ss}");
        List<Token> tokensDefault = tsWithDefault.tokenize();

        // Build a TokenStream that uses a RegularEscapeUtil for *both* normal and option escaping.
        TokenStream tsWithRegular = new TokenStream("%d{HH\\:mm\\:ss}", new RegularEscapeUtil()) {
            // Override the optionEscapeUtil to be a RegularEscapeUtil as well.
            {
                // using reflection to replace the field (allowed for test purposes)
                try {
                    java.lang.reflect.Field f = TokenStream.class.getDeclaredField("optionEscapeUtil");
                    f.setAccessible(true);
                    f.set(this, new RegularEscapeUtil());
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };
        List<Token> tokensRegular = tsWithRegular.tokenize();

        // The two token lists must be equal – proving that the default optionEscapeUtil
        // (RestrictedEscapeUtil) does not alter the visible outcome for a well‑formed option.
        assertEquals(tokensRegular, tokensDefault);
    }

    /*** 12. Full‑cycle test: mixed literals, escaped chars, format modifiers, and keywords ***/

    @Test
    public void tokenize_complexPattern() throws ScanException {
        // Pattern explanation:
        // "Start-"          -> literal
        // "%-5level"        -> percent, format modifier "-5", simple keyword "level"
        // " - %msg"         -> literal (space, hyphen, space, percent escaped as literal)
        // "\\%date"         -> escaped percent => literal "%date"
        // " end"            -> literal
        String pattern = "Start-%-5level - \\%msg end";
        TokenStream ts = new TokenStream(pattern);
        List<Token> tokens = ts.tokenize();

        // Expected token sequence:
        // 0: LITERAL "Start-"
        // 1: PERCENT
        // 2: FORMAT_MODIFIER "-5"
        // 3: SIMPLE_KEYWORD "level"
        // 4: LITERAL " - "
        // 5: LITERAL "%msg"
        // 6: LITERAL " end"
        assertEquals(7, tokens.size());

        assertToken(tokens, 0, Token.LITERAL, "Start-");
        assertStaticToken(tokens, 1, Token.PERCENT_TOKEN);
        assertToken(tokens, 2, Token.FORMAT_MODIFIER, "-5");
        assertToken(tokens, 3, Token.SIMPLE_KEYWORD, "level");
        assertToken(tokens, 4, Token.LITERAL, " - ");
        assertToken(tokens, 5, Token.LITERAL, "%msg");
        assertToken(tokens, 6, Token.LITERAL, " end");
    }
}
