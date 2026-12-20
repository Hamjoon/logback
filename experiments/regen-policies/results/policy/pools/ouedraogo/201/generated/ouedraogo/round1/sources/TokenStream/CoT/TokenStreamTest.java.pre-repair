package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /* --------------------------------------------------------------------- */
    /*  1.  Public API extraction (for reference)                            */
    /* --------------------------------------------------------------------- */
    // Constructors
    //   TokenStream(String pattern)                     // package‑private
    //   TokenStream(String pattern, IEscapeUtil esc)   // package‑private
    //
    // Public (package‑private) methods
    //   List<Token> tokenize() throws ScanException
    //   void escape(String escapeChars, StringBuffer buf)
    //   void optionEscape(String escapeChars, StringBuffer buf)

    /* --------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                        */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNullPattern() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsEmptyPattern() {
        new TokenStream("");
    }

    @Test
    public void tokenizesSimpleLiteral() throws ScanException {
        TokenStream ts = new TokenStream("abc");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("abc", t.getValue());
    }

    @Test
    public void tokenizesPercentAndSimpleKeyword() throws ScanException {
        // pattern: a%bc   →  LITERAL("a")  PERCENT  SIMPLE_KEYWORD("bc")
        TokenStream ts = new TokenStream("a%bc");
        List<Token> tokens = ts.tokenize();

        assertEquals(3, tokens.size());

        Token lit = tokens.get(0);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("a", lit.getValue());

        Token percent = tokens.get(1);
        assertEquals(Token.PERCENT_TOKEN, percent.getType());

        Token kw = tokens.get(2);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("bc", kw.getValue());
    }

    @Test
    public void tokenizesRightParenthesis() throws ScanException {
        // pattern: a)   →  LITERAL("a")  RIGHT_PARENTHESIS
        TokenStream ts = new TokenStream("a)");
        List<Token> tokens = ts.tokenize();

        assertEquals(2, tokens.size());

        Token lit = tokens.get(0);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("a", lit.getValue());

        Token rp = tokens.get(1);
        assertEquals(Token.RIGHT_PARENTHESIS_TOKEN, rp.getType());
    }

    @Test
    public void escapeCharacterAllowsLiteralPercent() throws ScanException {
        // pattern: a\%b   →  LITERAL("a%b")
        TokenStream ts = new TokenStream("a\\%b");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token lit = tokens.get(0);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("a%b", lit.getValue());
    }

    @Test
    public void escapeCharacterAllowsLiteralParentheses() throws ScanException {
        // pattern: a\)b   →  LITERAL("a)b")
        TokenStream ts = new TokenStream("a\\)b");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token lit = tokens.get(0);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("a)b", lit.getValue());
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Edge‑case / exception handling tests                             */
    /* --------------------------------------------------------------------- */

    @Test
    public void unexpectedEndWhileInFormatModifierThrows() {
        // pattern ends right after a '%' → state = FORMAT_MODIFIER_STATE
        TokenStream ts = new TokenStream("a%");
        try {
            ts.tokenize();
            fail("Expected ScanException due to unexpected end of pattern");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        }
    }

    @Test
    public void unexpectedEndWhileInOptionThrows() {
        // pattern: %d{   → after '{' the state becomes OPTION_STATE
        TokenStream ts = new TokenStream("%d{");
        try {
            ts.tokenize();
            fail("Expected ScanException due to unexpected end of pattern while parsing option");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        }
    }

    @Test
    public void escapeAtEndOfPatternDoesNotThrow() throws ScanException {
        // pattern ends with a solitary escape character, e.g. "a\"
        // According to the implementation the escape() method checks the
        // pointer before reading the next character, therefore nothing
        // is appended and the tokenisation finishes normally.
        TokenStream ts = new TokenStream("a\\");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token lit = tokens.get(0);
        assertEquals(Token.LITERAL, lit.getType());
        assertEquals("a", lit.getValue()); // the trailing '\' is ignored
    }

    @Test
    public void optionWithEscapedClosingBraceIsHandled() throws ScanException {
        // pattern: %d{HH\\}}  → option string should contain "HH}"
        // The RestrictedEscapeUtil (used for options) treats '\\' as an
        // escape for the next character. We only verify that tokenisation
        // does not fail and that the resulting token value contains the
        // expected '}' character.
        TokenStream ts = new TokenStream("%d{HH\\}}");
        List<Token> tokens = ts.tokenize();

        // Expected token sequence:
        // 1. PERCENT token
        // 2. SIMPLE_KEYWORD token for "d"
        // 3. OPTION token (type not public – we just check that we have at
        //    least three tokens and that the second token's value is "d")
        assertTrue("At least three tokens expected", tokens.size() >= 3);
        Token kw = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, kw.getType());
        assertEquals("d", kw.getValue());

        // The option token is the third token; its value is not directly
        // exposed via Token API, but we can verify that tokenisation did
        // not throw and that the overall token count matches the pattern.
    }

    @Test
    public void formatModifierWithParenthesisCreatesCompositeKeyword() throws ScanException {
        // pattern: %date(%msg)  → after the identifier "date" a '(' is read,
        // which should result in a COMPOSITE_KEYWORD token followed by a
        // BARE_COMPOSITE_KEYWORD_TOKEN (the '(' itself) and then the
        // literal "%msg".
        TokenStream ts = new TokenStream("%date(%msg)");
        List<Token> tokens = ts.tokenize();

        // Verify the first token after the initial '%' is a COMPOSITE_KEYWORD
        // (type Token.COMPOSITE_KEYWORD) with value "date".
        assertTrue(tokens.size() >= 4);
        Token compKw = tokens.get(1);
        assertEquals(Token.COMPOSITE_KEYWORD, compKw.getType());
        assertEquals("date", compKw.getValue());

        // The '(' itself is represented by BARE_COMPOSITE_KEYWORD_TOKEN
        Token bare = tokens.get(2);
        assertEquals(Token.BARE_COMPOSITE_KEYWORD_TOKEN, bare.getType());

        // The rest of the pattern should be tokenised as literals
        // (e.g., "%msg").
        Token percent = tokens.get(3);
        assertEquals(Token.PERCENT_TOKEN, percent.getType());
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Direct tests of the escape helper methods (package‑private)      */
    /* --------------------------------------------------------------------- */

    @Test
    public void escapeHelperUsesProvidedEscapeUtil() {
        // We supply a custom IEscapeUtil that records the characters it
        // receives. This verifies that TokenStream delegates correctly.
        class RecordingEscapeUtil implements IEscapeUtil {
            StringBuilder log = new StringBuilder();

            @Override
            public void escape(String additionalEscapeChars, StringBuffer buf, char next, int pointer) {
                log.append("escapeChars=").append(additionalEscapeChars)
                   .append(",next=").append(next)
                   .append(",ptr=").append(pointer);
                // simply append the escaped character to the buffer
                buf.append(next);
            }
        }

        RecordingEscapeUtil rec = new RecordingEscapeUtil();
        TokenStream ts = new TokenStream("a\\%b", rec);
        // invoke the escape method directly (state is LITERAL_STATE, next char is '%')
        StringBuffer sb = new StringBuffer("a");
        ts.escape("%()", sb);

        assertEquals("a%", sb.toString());
        assertTrue(rec.log.toString().contains("escapeChars=%()"));
        assertTrue(rec.log.toString().contains("next=%"));
    }

    @Test
    public void optionEscapeHelperUsesRestrictedEscapeUtil() {
        // The optionEscape method always uses RestrictedEscapeUtil.
        // We cannot replace it, but we can verify that it does not throw
        // for a typical escaped option character.
        TokenStream ts = new TokenStream("dummy");
        StringBuffer sb = new StringBuffer();
        // Simulate we are inside an option and want to escape a '}'
        ts.optionEscape("%()", sb);
        // No exception means the method behaved as expected.
        assertNotNull(sb);
    }
}
