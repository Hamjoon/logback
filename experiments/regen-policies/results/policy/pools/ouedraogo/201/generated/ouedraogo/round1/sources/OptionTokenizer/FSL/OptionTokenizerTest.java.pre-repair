package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static ch.qos.logback.core.CoreConstants.*;
import static ch.qos.logback.core.pattern.parser.TokenizerState.*;
import static org.junit.Assert.*;

public class OptionTokenizerTest {

    /**
     * Helper to inject values into the package‑private fields of {@link TokenStream}.
     */
    private static void setField(Object target, String name, Object value) {
        try {
            Field f = TokenStream.class.getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Creates a {@link TokenStream} that is ready for {@link OptionTokenizer#tokenize(char, List)}.
     *
     * @param pattern the raw pattern string (must end with a '}')
     * @return a configured TokenStream
     */
    private static TokenStream createTokenStream(String pattern) {
        TokenStream ts = new TokenStream();
        setField(ts, "pattern", pattern);
        setField(ts, "patternLength", pattern.length());
        // pointer will point to the character *after* the first one that we pass to tokenize
        setField(ts, "pointer", 1);
        // initial state is irrelevant for OptionTokenizer, but we set it to a known value
        setField(ts, "state", OPTION_STATE);
        return ts;
    }

    @Test
    public void testSimpleCommaSeparatedOptions() throws Exception {
        // pattern: foo,  bar ,baz}
        String pattern = "foo,  bar ,baz}";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        // One token should be emitted
        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        assertEquals(Token.OPTION, token.getType());

        List<String> expected = Arrays.asList("foo", "bar", "baz");
        assertEquals(expected, token.getOptionsList());

        // after emission the TokenStream state must be LITERAL_STATE
        Field stateField = TokenStream.class.getDeclaredField("state");
        stateField.setAccessible(true);
        assertEquals(LITERAL_STATE, stateField.get(ts));
    }

    @Test
    public void testQuotedOptionsWithDifferentQuotes() throws Exception {
        // pattern: 'foo,bar',"baz qux"}   – commas inside quotes must be preserved
        String pattern = "'foo,bar',\"baz qux\"}";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        List<String> expected = Arrays.asList("foo,bar", "baz qux");
        assertEquals(expected, token.getOptionsList());
    }

    @Test
    public void testEscapedQuoteInsideSingleQuotedOption() throws Exception {
        // pattern: 'foo\'s bar'}  -> the escaped single quote should become a literal quote
        // note: ESCAPE_CHAR is '\\' (backslash)
        String pattern = "'foo\\'s bar'}";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new AsIsEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        List<String> expected = Arrays.asList("foo's bar");
        assertEquals(expected, token.getOptionsList());
    }

    @Test
    public void testEscapedDoubleQuoteInsideDoubleQuotedOption() throws Exception {
        // pattern: "foo\"bar"}  -> the escaped double quote should be kept
        String pattern = "\"foo\\\"bar\"}";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts, new AsIsEscapeUtil());

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        List<String> expected = Arrays.asList("foo\"bar");
        assertEquals(expected, token.getOptionsList());
    }

    @Test
    public void testMissingClosingBraceThrowsScanException() {
        // pattern without the terminating '}'
        String pattern = "foo,bar";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);

        List<Token> tokenList = new ArrayList<>();
        try {
            tokenizer.tokenize(pattern.charAt(0), tokenList);
            fail("Expected ScanException because pattern does not end with '}'");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        }
    }

    @Test
    public void testUnclosedQuoteThrowsScanException() {
        // pattern: 'foo,bar}   – opening quote never closed
        String pattern = "'foo,bar}";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);

        List<Token> tokenList = new ArrayList<>();
        try {
            tokenizer.tokenize(pattern.charAt(0), tokenList);
            fail("Expected ScanException because of unclosed quote");
        } catch (ScanException e) {
            assertTrue(e.getMessage().contains("Unexpected end of pattern string"));
        }
    }

    @Test
    public void testWhitespaceAndTabAreIgnoredBetweenOptions() throws Exception {
        // pattern contains spaces, tabs and newlines that should be ignored
        String pattern = "  foo,\t\n\r  bar ,\t'baz qux' }";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        List<String> expected = Arrays.asList("foo", "bar", "baz qux");
        assertEquals(expected, token.getOptionsList());
    }

    @Test
    public void testOptionListIsTrimmedInRawModeButNotInQuotedMode() throws Exception {
        // raw option with leading/trailing spaces should be trimmed,
        // quoted option should preserve internal spaces.
        String pattern = "  abc  ,\"  def  \" }";
        TokenStream ts = createTokenStream(pattern);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);

        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(pattern.charAt(0), tokenList);

        assertEquals(1, tokenList.size());
        Token token = tokenList.get(0);
        List<String> expected = Arrays.asList("abc", "  def  ");
        assertEquals(expected, token.getOptionsList());
    }
}
