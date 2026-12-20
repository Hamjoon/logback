package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static ch.qos.logback.core.CoreConstants.*;
import static org.junit.Assert.*;

public class OptionTokenizerTest {

    /** Helper to create a TokenStream with the required package‑private fields set. */
    private TokenStream newTokenStream(String pattern, int pointer) throws Exception {
        TokenStream ts = new TokenStream();

        // pattern
        Field fPattern = TokenStream.class.getDeclaredField("pattern");
        fPattern.setAccessible(true);
        fPattern.set(ts, pattern);

        // patternLength
        Field fLength = TokenStream.class.getDeclaredField("patternLength");
        fLength.setAccessible(true);
        fLength.setInt(ts, pattern.length());

        // pointer (the index of the next character to read)
        Field fPointer = TokenStream.class.getDeclaredField("pointer");
        fPointer.setAccessible(true);
        fPointer.setInt(ts, pointer);

        // state – initialise to a dummy value; the tokenizer will overwrite it.
        Field fState = TokenStream.class.getDeclaredField("state");
        fState.setAccessible(true);
        fState.set(ts, TokenizerState.OPTION_STATE);

        return ts;
    }

    /** Simple escape util that just appends the escaped character – good enough for our tests. */
    private static class SimpleEscapeUtil implements IEscapeUtil {
        @Override
        public void escape(String additionalEscapeChars, StringBuffer buf, char next, int pointer) {
            // The AsIsEscapeUtil simply appends the next character.
            buf.append(next);
        }
    }

    @Test
    public void testRawOptionsSeparatedByComma() throws Exception {
        String pattern = "option1,option2}";
        TokenStream ts = newTokenStream(pattern, 1); // pointer after the first char
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokens = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokens);

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.OPTION, t.getType());
        List<String> opts = t.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("option1", opts.get(0));
        assertEquals("option2", opts.get(1));

        // tokenStream state must be switched to LITERAL_STATE
        Field fState = TokenStream.class.getDeclaredField("state");
        fState.setAccessible(true);
        assertEquals(TokenizerState.LITERAL_STATE, fState.get(ts));
    }

    @Test
    public void testQuotedOptionWithSpacesAndDoubleQuotes() throws Exception {
        // pattern: "\"foo bar\",baz}"
        String pattern = "\"foo bar\",baz}";
        TokenStream ts = newTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokens = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokens);

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.OPTION, t.getType());
        List<String> opts = t.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("foo bar", opts.get(0)); // quoted part, no trimming
        assertEquals("baz", opts.get(1));
    }

    @Test
    public void testEscapedQuoteInsideQuotedOption() throws Exception {
        // pattern: "\"foo\\\"bar\",qux}"
        // The backslash is the ESCAPE_CHAR defined in CoreConstants.
        String pattern = "\"foo\\\"bar\",qux}";
        TokenStream ts = newTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokens = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokens);

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.OPTION, t.getType());
        List<String> opts = t.getOptionsList();
        assertEquals(2, opts.size());
        // The escaped double‑quote should appear in the resulting option.
        assertEquals("foo\"bar", opts.get(0));
        assertEquals("qux", opts.get(1));
    }

    @Test
    public void testSingleQuotedOption() throws Exception {
        // pattern: "'single quoted',plain}"
        String pattern = "'single quoted',plain}";
        TokenStream ts = newTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokens = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokens);

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        assertEquals(Token.OPTION, t.getType());
        List<String> opts = t.getOptionsList();
        assertEquals(2, opts.size());
        assertEquals("single quoted", opts.get(0));
        assertEquals("plain", opts.get(1));
    }

    @Test
    public void testWhitespaceIsTrimmedInRawMode() throws Exception {
        // pattern: "  opt1  ,   opt2   }"
        String pattern = "  opt1  ,   opt2   }";
        TokenStream ts = newTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokens = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokens);

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        List<String> opts = t.getOptionsList();
        assertEquals("opt1", opts.get(0));
        assertEquals("opt2", opts.get(1));
    }

    @Test
    public void testUnexpectedEndWithoutClosingBrace() throws Exception {
        String pattern = "option1,option2";
        TokenStream ts = newTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokens = new ArrayList<>();
        try {
            tokenizer.tokenize(pattern.charAt(0), tokens);
            fail("Expected ScanException because the pattern does not end with a right curly brace");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        }
    }

    @Test
    public void testUnexpectedEndWhileInsideQuotedSection() throws Exception {
        // pattern: "\"unclosed"
        String pattern = "\"unclosed}";
        // The closing brace appears, but the quoted section never terminates before it.
        TokenStream ts = newTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokens = new ArrayList<>();
        try {
            tokenizer.tokenize(pattern.charAt(0), tokens);
            fail("Expected ScanException because the quoted section is not closed before the right brace");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        }
    }

    @Test
    public void testCommaImmediatelyAfterOpeningBraceYieldsEmptyOptionList() throws Exception {
        // pattern: ",}"
        String pattern = ",}";
        TokenStream ts = newTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokens = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokens);

        assertEquals(1, tokens.size());
        Token t = tokens.get(0);
        // No options – the empty string before the comma is trimmed away.
        assertTrue(t.getOptionsList().isEmpty());
    }

    @Test
    public void testEscapeCharOutsideQuotesIsTreatedAsLiteral() throws Exception {
        // pattern: "a\\b}" – the backslash is not special outside a quoted section.
        String pattern = "a\\b}";
        TokenStream ts = newTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new SimpleEscapeUtil());

        List<Token> tokens = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokens);

        Token t = tokens.get(0);
        List<String> opts = t.getOptionsList();
        assertEquals(1, opts.size());
        assertEquals("a\\b", opts.get(0));
    }
}
