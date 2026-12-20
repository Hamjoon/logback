package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.pattern.util.RestrictedEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class TokenStreamTest {

    /* ----------------------------------------------------------------------
     *  List of public methods (including constructors) in TokenStream
     * ----------------------------------------------------------------------
     *
     *  1. TokenStream(String pattern)                              // ctor for testing
     *  2. TokenStream(String pattern, IEscapeUtil escapeUtil)    // ctor
     *  3. List<Token> tokenize() throws ScanException
     *  4. void escape(String escapeChars, StringBuffer buf)
     *  5. void optionEscape(String escapeChars, StringBuffer buf)
     *
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsNullPattern() {
        new TokenStream(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void constructorRejectsEmptyPattern() {
        new TokenStream("");
    }

    @Test
    public void tokenizeSimpleLiteral() throws ScanException {
        TokenStream ts = new TokenStream("abc");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("abc", t.getValue());
    }

    @Test
    public void tokenizePercentAndSimpleKeyword() throws ScanException {
        TokenStream ts = new TokenStream("%msg");
        List<Token> tokens = ts.tokenize();

        assertEquals(2, tokens.size());
        assertEquals(Token.PERCENT_TOKEN, tokens.get(0));                       // literal '%' token
        Token keyword = tokens.get(1);
        assertEquals(Token.SIMPLE_KEYWORD, keyword.getType());
        assertEquals("msg", keyword.getValue());
    }

    @Test
    public void escapedPercentBecomesLiteral() throws ScanException {
        // pattern: "\%msg"  (backslash escapes the percent)
        TokenStream ts = new TokenStream("\\%msg");
        List<Token> tokens = ts.tokenize();

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("%msg", t.getValue());
    }

    @Test
    public void rightParenthesisIsRecognised() throws ScanException {
        TokenStream ts = new TokenStream("abc)");
        List<Token> tokens = ts.tokenize();

        assertEquals(2, tokens.size());
        Token literal = tokens.get(0);
        assertEquals(Token.LITERAL, literal.getType());
        assertEquals("abc", literal.getValue());

        assertEquals(Token.RIGHT_PARENTHESIS_TOKEN, tokens.get(1));
    }

    @Test
    public void escapeUtilityIsInvokedForEscapedCharacters() throws ScanException {
        // custom escape util that simply appends the escaped character and records the call
        class RecordingEscapeUtil implements IEscapeUtil {
            final List<Character> recorded = new ArrayList<>();
            @Override
            public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
                recorded.add(next);
                buf.append(next); // mimic simple escaping behaviour
            }
        }

        RecordingEscapeUtil esc = new RecordingEscapeUtil();
        TokenStream ts = new TokenStream("\\%(", esc); // pattern: \%(
        List<Token> tokens = ts.tokenize();

        // The escape util should have been called twice:
        // 1) for escaping '%' (next = '%')
        // 2) for escaping '(' (next = '(')
        assertEquals(2, esc.recorded.size());
        assertEquals('%', esc.recorded.get(0).charValue());
        assertEquals('(', esc.recorded.get(1).charValue());

        // After escaping both characters we expect a single literal token containing "%("
        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("%(", t.getValue());
    }

    @Test
    public void optionEscapeUtilityIsUsedInsideOptionState() throws ScanException {
        // We'll trigger OPTION_STATE by using a keyword followed by a left curly brace
        class RecordingOptionEscapeUtil implements IEscapeUtil {
            final List<Character> recorded = new ArrayList<>();
            @Override
            public void escape(String escapeChars, StringBuffer buf, char next, int pointer) {
                recorded.add(next);
                buf.append(next); // simple behaviour
            }
        }

        // Use the regular escape util for the main stream, but substitute the internal
        // optionEscapeUtil via reflection (allowed because the field is package‑private).
        TokenStream ts = new TokenStream("%msg{a\\}b}");
        // replace the default RestrictedEscapeUtil with our recording implementation
        RecordingOptionEscapeUtil optEsc = new RecordingOptionEscapeUtil();
        ts.optionEscapeUtil = optEsc; // direct field access – same package

        List<Token> tokens = ts.tokenize();

        // The option contains an escaped '}' character, therefore the escape util must
        // have been called once with next = '}'
        assertEquals(1, optEsc.recorded.size());
        assertEquals('}', optEsc.recorded.get(0).charValue());

        // We are not asserting the exact token list for the option because OptionTokenizer
        // is not part of the supplied source. The test only guarantees that the option
        // escape path is exercised without throwing.
        assertNotNull(tokens);
        assertFalse(tokens.isEmpty());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test(expected = ScanException.class)
    public void tokenizeEndsInFormatModifierStateThrows() throws ScanException {
        // pattern ends directly after '%' – the scanner will be in FORMAT_MODIFIER_STATE
        TokenStream ts = new TokenStream("%");
        ts.tokenize(); // should throw ScanException
    }

    @Test(expected = ScanException.class)
    public void tokenizeEndsInOptionStateThrows() throws ScanException {
        // pattern ends after an opening curly brace – the scanner will be in OPTION_STATE
        TokenStream ts = new TokenStream("%msg{");
        ts.tokenize(); // should throw ScanException
    }

    @Test
    public void escapeDoesNothingWhenAtEndOfPattern() throws ScanException {
        // pattern ends with a single backslash – escape() sees that pointer == length
        TokenStream ts = new TokenStream("\\");
        // Calling tokenize() will go through handleLiteralState which will invoke escape()
        // but there is no next character, therefore nothing is appended.
        List<Token> tokens = ts.tokenize();

        // The result is a single literal token with empty value (because nothing was added)
        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.LITERAL, t.getType());
        assertEquals("", t.getValue());
    }

    @Test
    public void optionEscapeDoesNothingWhenAtEndOfPattern() {
        // Directly test the optionEscape method – it should silently ignore when no next char.
        TokenStream ts = new TokenStream("%msg{}"); // any non‑null pattern works
        StringBuffer sb = new StringBuffer();
        // Position pointer is at end, so optionEscape will not modify sb
        ts.optionEscape("%{}", sb);
        assertEquals(0, sb.length());
    }
}
