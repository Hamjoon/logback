package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /** Helper that returns the token types as an int array for easier assertions. */
    private static int[] tokenTypes(List<Token> tokens) {
        int[] types = new int[tokens.size()];
        for (int i = 0; i < tokens.size(); i++) {
            types[i] = tokens.get(i).getType();
        }
        return types;
    }

    /** Helper that returns the token values as a String array (null for tokens without value). */
    private static String[] tokenValues(List<Token> tokens) {
        String[] values = new String[tokens.size()];
        for (int i = 0; i < tokens.size(); i++) {
            values[i] = tokens.get(i).getValue();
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
    public void literalOnlyIsReturnedAsSingleToken() throws ScanException {
        TokenStream ts = new TokenStream("Hello World");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        assertEquals(Token.LITERAL, tokens.get(0).getType());
        assertEquals("Hello World", tokens.get(0).getValue());
    }

    @Test
    public void escapedPercentBecomesLiteral() throws ScanException {
        // pattern: "Score\%100"
        TokenStream ts = new TokenStream("Score\\%100");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        assertEquals(Token.LITERAL, tokens.get(0).getType());
        assertEquals("Score%100", tokens.get(0).getValue());
    }

    @Test
    public void simplePercentKeyword() throws ScanException {
        // pattern: "%msg"
        TokenStream ts = new TokenStream("%msg");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT token, SIMPLE_KEYWORD token with value "msg"
        assertEquals(2, tokens.size());
        assertSame(Token.PERCENT_TOKEN, tokens.get(0));
        assertEquals(Token.SIMPLE_KEYWORD, tokens.get(1).getType());
        assertEquals("msg", tokens.get(1).getValue());
    }

    @Test
    public void formatModifierWithNumber() throws ScanException {
        // pattern: "%5p"
        TokenStream ts = new TokenStream("%5p");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT token, FORMAT_MODIFIER token ("5"), SIMPLE_KEYWORD token ("p")
        assertEquals(3, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token fmtToken = tokens.get(1);
        assertEquals(Token.FORMAT_MODIFIER, fmtToken.getType());
        assertEquals("5", fmtToken.getValue());

        Token kwToken = tokens.get(2);
        assertEquals(Token.SIMPLE_KEYWORD, kwToken.getType());
        assertEquals("p", kwToken.getValue());
    }

    @Test
    public void compositeKeywordWithParentheses() throws ScanException {
        // pattern: "%caller()"
        TokenStream ts = new TokenStream("%caller()");
        List<Token> tokens = ts.tokenize();

        // Expected: PERCENT token, COMPOSITE_KEYWORD token ("caller"), RIGHT_PARENTHESIS token
        assertEquals(3, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token compToken = tokens.get(1);
        assertEquals(Token.COMPOSITE_KEYWORD, compToken.getType());
        assertEquals("caller", compToken.getValue());

        assertSame(Token.RIGHT_PARENTHESIS_TOKEN, tokens.get(2));
    }

    @Test
    public void escapedPercentInsideKeyword() throws ScanException {
        // pattern: "%msg\%more"
        TokenStream ts = new TokenStream("%msg\\%more");
        List<Token> tokens = ts.tokenize();

        // Expected sequence:
        // 1. PERCENT token
        // 2. SIMPLE_KEYWORD token "msg"
        // 3. LITERAL token "%more"
        assertEquals(3, tokens.size());

        assertSame(Token.PERCENT_TOKEN, tokens.get(0));

        Token kwToken = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kwToken.getType());
        assertEquals("msg", kwToken.getValue());

        Token litToken = tokens.get(2);
        assertEquals(Token.LITERAL, litToken.getType());
        assertEquals("%more", litToken.getValue());
    }

    @Test
    public void rightParenthesisTransitionsToLiteral() throws ScanException {
        // pattern: "abc)def"
        TokenStream ts = new TokenStream("abc)def");
        List<Token> tokens = ts.tokenize();

        // Expected: LITERAL "abc", RIGHT_PARENTHESIS token, LITERAL "def"
        assertEquals(3, tokens.size());

        Token t0 = tokens.get(0);
        assertEquals(Token.LITERAL, t0.getType());
        assertEquals("abc", t0.getValue());

        assertSame(Token.RIGHT_PARENTHESIS_TOKEN, tokens.get(1));

        Token t2 = tokens.get(2);
        assertEquals(Token.LITERAL, t2.getType());
        assertEquals("def", t2.getValue());
    }

    @Test
    public void unexpectedEndAfterPercentThrowsScanException() {
        // pattern: "%"
        TokenStream ts = new TokenStream("%");
        try {
            ts.tokenize();
            fail("Expected ScanException due to unexpected end of pattern");
        } catch (ScanException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unexpected end of pattern"));
        }
    }

    @Test
    public void unexpectedEndInsideOptionThrowsScanException() {
        // pattern: "%d{HH:mm"
        TokenStream ts = new TokenStream("%d{HH:mm");
        try {
            ts.tokenize();
            fail("Expected ScanException due to unclosed option");
        } catch (ScanException e) {
            assertThat(e.getMessage(), Matchers.containsString("Unexpected end of pattern"));
        }
    }

    @Test
    public void escapeMethodProcessesNextCharacter() throws Exception {
        // Directly test the package‑private escape method.
        // Pattern: "\%x" – the escape should turn the escaped '%' into a literal '%'.
        TokenStream ts = new TokenStream("\\%x");
        // Manually invoke the escape logic that would be used in LITERAL_STATE.
        // After construction the pointer is at 0; we force the pointer to be 1 (after the backslash)
        java.lang.reflect.Field ptrField = TokenStream.class.getDeclaredField("pointer");
        ptrField.setAccessible(true);
        ptrField.setInt(ts, 1); // point to the character after the backslash

        java.lang.reflect.Field bufField = TokenStream.class.getDeclaredField("state");
        // not needed – we just need a buffer
        java.lang.reflect.Method escapeMethod = TokenStream.class.getDeclaredMethod("escape", String.class, StringBuffer.class);
        escapeMethod.setAccessible(true);
        StringBuffer buf = new StringBuffer();
        escapeMethod.invoke(ts, "%()", buf);

        // The next character was '%', so buf should now contain "%"
        assertEquals("%", buf.toString());
    }
}
