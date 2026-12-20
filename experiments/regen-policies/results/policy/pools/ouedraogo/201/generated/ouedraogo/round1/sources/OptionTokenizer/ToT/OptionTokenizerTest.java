package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.util.AsIsEscapeUtil;
import ch.qos.logback.core.pattern.util.IEscapeUtil;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class OptionTokenizerTest {

    /** Utility to create a {@link TokenStream} with the internal fields initialised. */
    private TokenStream newTokenStream(String pattern, int pointer) throws Exception {
        TokenStream ts = new TokenStream();

        // The real TokenStream class (in Logback) contains the following package‑private fields:
        //   String pattern;
        //   int patternLength;
        //   int pointer;
        //   TokenizerState state;
        // They are not visible here, therefore we set them via reflection.
        Field fPattern = TokenStream.class.getDeclaredField("pattern");
        fPattern.setAccessible(true);
        fPattern.set(ts, pattern);

        Field fLength = TokenStream.class.getDeclaredField("patternLength");
        fLength.setAccessible(true);
        fLength.setInt(ts, pattern.length());

        Field fPointer = TokenStream.class.getDeclaredField("pointer");
        fPointer.setAccessible(true);
        fPointer.setInt(ts, pointer);

        Field fState = TokenStream.class.getDeclaredField("state");
        fState.setAccessible(true);
        // initialise to a neutral state; the exact value does not matter for the tests
        fState.set(ts, TokenizerState.OPTION_STATE);

        return ts;
    }

    /** Helper that runs the tokenizer and returns the single token that must have been produced. */
    private Token runTokenizer(String fullPattern, char firstChar, int firstCharPos) throws Exception {
        TokenStream ts = newTokenStream(fullPattern, firstCharPos);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize(firstChar, tokenList);
        assertEquals("Exactly one token must be emitted", 1, tokenList.size());
        return tokenList.get(0);
    }

    @Test
    public void testRawOptionIsTrimmedAndCollected() throws Exception {
        // pattern:  "  abc  }"
        String pattern = "  abc  }";
        // first character is the first non‑space 'a', pointer points to the character after it (index 1)
        Token token = runTokenizer(pattern, 'a', 1);
        assertEquals(Token.OPTION, token.getType());
        List<String> opts = token.getOptionsList();
        assertEquals(1, opts.size());
        // whitespace must be trimmed
        assertEquals("abc", opts.get(0));
    }

    @Test
    public void testMultipleRawOptionsSeparatedByComma() throws Exception {
        // pattern: "one,two , three}"
        String pattern = "one,two , three}";
        // first char is 'o' at index 0, pointer after it is 1
        Token token = runTokenizer(pattern, 'o', 1);
        List<String> opts = token.getOptionsList();
        assertEquals(3, opts.size());
        assertEquals("one", opts.get(0));
        assertEquals("two", opts.get(1));          // trailing space trimmed
        assertEquals("three", opts.get(2));
    }

    @Test
    public void testQuotedOptionKeepsCommasAndSpaces() throws Exception {
        // pattern: "\"a, b\",c }"
        String pattern = "\"a, b\",c }";
        // first char is the opening quote at index 0, pointer after it is 1
        Token token = runTokenizer(pattern, '"', 1);
        List<String> opts = token.getOptionsList();
        assertEquals(2, opts.size());
        // the quoted part must preserve the comma and spaces
        assertEquals("a, b", opts.get(0));
        // the second raw option is trimmed
        assertEquals("c", opts.get(1));
    }

    @Test
    public void testEscapedQuoteInsideQuotedOption() throws Exception {
        // pattern: "\"a\\\"b\",d}"
        // The back‑slash is the escape character defined in CoreConstants.ESCAPE_CHAR.
        String pattern = "\"a\\\"b\",d}";
        Token token = runTokenizer(pattern, '"', 1);
        List<String> opts = token.getOptionsList();
        assertEquals(2, opts.size());
        // The escaped quote must become a literal quote inside the option
        assertEquals("a\"b", opts.get(0));
        assertEquals("d", opts.get(1));
    }

    @Test
    public void testOptionTokenizerEndsAtClosingBrace() throws Exception {
        // pattern: "val}"
        String pattern = "val}";
        Token token = runTokenizer(pattern, 'v', 1);
        assertEquals(1, token.getOptionsList().size());
        assertEquals("val", token.getOptionsList().get(0));
    }

    @Test(expected = ScanException.class)
    public void testMissingClosingBraceThrowsException() throws Exception {
        // pattern without the terminating '}'
        String pattern = "incomplete";
        // start with first char 'i' and pointer after it (1)
        TokenStream ts = newTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize('i', tokenList);
    }

    @Test(expected = ScanException.class)
    public void testUnclosedQuoteThrowsException() throws Exception {
        // pattern: "\"unclosed"
        String pattern = "\"unclosed";
        TokenStream ts = newTokenStream(pattern, 1); // pointer after opening quote
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize('"', tokenList);
    }

    @Test
    public void testEscapeMethodAppendsEscapedCharacter() throws Exception {
        // pattern: "x\\y}"
        // We'll invoke escape() directly to verify that it delegates to IEscapeUtil correctly.
        String pattern = "x\\y}";
        TokenStream ts = newTokenStream(pattern, 2); // pointer points to the character after '\\'
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        StringBuffer buf = new StringBuffer("x");
        // The escape method will read the next character ('y') and let AsIsEscapeUtil append it.
        tokenizer.escape(String.valueOf('\\'), buf);
        assertEquals("xy", buf.toString());

        // Ensure the internal pointer has advanced (it should now point to '}')
        Field fPointer = TokenStream.class.getDeclaredField("pointer");
        fPointer.setAccessible(true);
        int pointerAfter = fPointer.getInt(ts);
        assertEquals(3, pointerAfter);
    }

    @Test
    public void testEmitOptionTokenChangesTokenizerState() throws Exception {
        String pattern = "z}";
        TokenStream ts = newTokenStream(pattern, 1);
        OptionTokenizer tokenizer = new OptionTokenizer(ts);
        List<Token> tokenList = new ArrayList<>();
        tokenizer.tokenize('z', tokenList);
        // After emission the TokenStream.state must be LITERAL_STATE
        Field fState = TokenStream.class.getDeclaredField("state");
        fState.setAccessible(true);
        TokenizerState state = (TokenizerState) fState.get(ts);
        assertEquals(TokenizerState.LITERAL_STATE, state);
    }
}
