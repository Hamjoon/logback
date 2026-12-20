package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.spi.ScanException;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Parser_getNextToken_Test {

    /**
     * List of tokens generated from the pattern.
     */
    List<Token> tokenList;

    /**
     * Index of the next token to be returned.
     */
    int pointer = 0;

    /**
     * Utility to create a {@link Parser} with a predefined token list and pointer.
     */
    private static Parser<Object> createParser(List<Token> tokenList, int pointer) throws Exception {
        // Use a *non‑empty* pattern string – the pattern itself is irrelevant because we
        // will overwrite the internal state via reflection.
        Parser<Object> parser = new Parser<>("[dummy]");
        // tokenList is declared as final, but reflection can still modify it.
        Field listField = Parser.class.getDeclaredField("tokenList");
        listField.setAccessible(true);
        listField.set(parser, tokenList);
        // pointer is package‑private; make it accessible and set the desired value.
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, pointer);
        return parser;
    }

    /**
     * Verify that a simple pattern yields a literal token followed by a
     * {@code %} token and a simple‑keyword token, and that {@code null} is
     * returned after the last token.
     */
    @Test
    void getNextToken_simplePattern() throws ScanException {
        // pattern: literal "hello", followed by "%xyz"
        Parser<Object> parser = new Parser<>("hello%xyz");
        // 1st token – the literal part
        Token t1 = parser.getNextToken();
        assertNotNull(t1, "first token should not be null");
        assertEquals("hello", t1.getValue().toString(), "first token value should be the literal text");
        // 2nd token – the '%' character
        Token t2 = parser.getNextToken();
        assertNotNull(t2, "second token should not be null");
        assertEquals("%", t2.getValue().toString(), "second token should be the percent sign");
        // 3rd token – the simple keyword 'xyz'
        Token t3 = parser.getNextToken();
        assertNotNull(t3, "third token should not be null");
        assertEquals("xyz", t3.getValue().toString(), "third token should be the keyword");
        // No more tokens – should return null
        Token t4 = parser.getNextToken();
        assertNull(t4, "after the last token getNextToken() must return null");
    }

    /**
     * Verify that escaped characters are treated as part of a literal token.
     * The pattern {@code "a\\%b"} should be tokenised as a single literal token
     * with the value {@code "a%b"}.
     */
    @Test
    void getNextToken_escapedPercent() throws ScanException {
        Parser<Object> parser = new Parser<>("a\\%b");
        Token t1 = parser.getNextToken();
        assertNotNull(t1, "escaped pattern should produce a token");
        assertEquals("a%b", t1.getValue().toString(), "escaped percent must be part of the literal token");
        // End of stream
        assertNull(parser.getNextToken(), "no further tokens expected");
    }

    /**
     * Verify that a pattern containing a composite expression yields the
     * expected sequence of tokens and that the pointer is correctly advanced.
     *
     * Pattern: {@code "x%(%y)"} expands to:
     *   literal "x"
     *   '%' token
     *   '(' token (LEFT_PARENTHESIS)
     *   simple keyword "y"
     *   ')' token (RIGHT_PARENTHESIS)
     */
    @Test
    void getNextToken_compositeExpression() throws ScanException {
        Parser<Object> parser = new Parser<>("x%(%y)");
        // literal "x"
        assertEquals("x", parser.getNextToken().getValue().toString());
        // '%' token
        assertEquals("%", parser.getNextToken().getValue().toString());
        // '(' token – left parenthesis
        assertEquals("(", parser.getNextToken().getValue().toString());
        // simple keyword "y"
        assertEquals("y", parser.getNextToken().getValue().toString());
        // ')' token – right parenthesis
        assertEquals(")", parser.getNextToken().getValue().toString());
        // stream exhausted
        assertNull(parser.getNextToken());
    }

    /**
     * Ensure that calling {@code getNextToken()} repeatedly after the stream is
     * exhausted consistently returns {@code null} and does not throw.
     */
    @Test
    void getNextToken_multipleNullCalls() throws ScanException {
        Parser<Object> parser = new Parser<>("abc");
        // consume the only token
        assertNotNull(parser.getNextToken());
        // first null
        assertNull(parser.getNextToken());
        // subsequent calls must keep returning null
        assertNull(parser.getNextToken());
        assertNull(parser.getNextToken());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNextToken_normalProgression() throws Exception {
        // token list with two distinct tokens
        Token tokenA = mock(Token.class);
        Token tokenB = mock(Token.class);
        List<Token> list = Arrays.asList(tokenA, tokenB);
        Parser<Object> parser = createParser(list, 0);
        // first call – should return tokenA and advance pointer to 1
        Token first = parser.getNextToken();
        assertSame(tokenA, first, "First call must return the token at index 0");
        // second call – should return tokenB and advance pointer to 2
        Token second = parser.getNextToken();
        assertSame(tokenB, second, "Second call must return the token at index 1");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNextToken_emptyTokenList() throws Exception {
        Parser<Object> parser = createParser(Collections.emptyList(), 0);
        assertNull(parser.getNextToken(), "Empty token list must yield null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNextToken_singleElementThenNull() throws Exception {
        Token tokenX = mock(Token.class);
        Parser<Object> parser = createParser(Collections.singletonList(tokenX), 0);
        // first call – returns the only token
        Token first = parser.getNextToken();
        assertSame(tokenX, first, "First call should return the sole token");
        // second call – list exhausted, must return null
        assertNull(parser.getNextToken(), "Second call after exhaustion must return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNextToken_multipleNullCallsAfterExhaustion() throws Exception {
        Parser<Object> parser = createParser(Collections.emptyList(), 0);
        // first call already returns null
        assertNull(parser.getNextToken(), "First call on empty list must be null");
        // subsequent calls must continue to return null
        assertNull(parser.getNextToken(), "Second call must still be null");
        assertNull(parser.getNextToken(), "Third call must still be null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNextToken_nonZeroInitialPointer() throws Exception {
        Token tokenA = mock(Token.class);
        Token tokenB = mock(Token.class);
        Token tokenC = mock(Token.class);
        List<Token> list = Arrays.asList(tokenA, tokenB, tokenC);
        // start at index 1 (tokenB)
        Parser<Object> parser = createParser(list, 1);
        // first call – should return tokenB
        Token first = parser.getNextToken();
        assertSame(tokenB, first, "With pointer=1, first call must return tokenB");
        // second call – should return tokenC
        Token second = parser.getNextToken();
        assertSame(tokenC, second, "Second call must return tokenC");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNextToken_pointerBeyondSize() throws Exception {
        Token tokenX = mock(Token.class);
        Token tokenY = mock(Token.class);
        List<Token> list = Arrays.asList(tokenX, tokenY);
        // pointer > size
        Parser<Object> parser = createParser(list, 5);
        assertNull(parser.getNextToken(), "Pointer beyond list size must immediately return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getNextToken_listWithNullElements() throws Exception {
        Token tokenA = mock(Token.class);
        Token tokenB = mock(Token.class);
        // list: tokenA, null, tokenB
        List<Token> list = Arrays.asList(tokenA, null, tokenB);
        // ---- pointer = 0 -------------------------------------------------
        Parser<Object> parser0 = createParser(list, 0);
        Token first = parser0.getNextToken();
        assertSame(tokenA, first, "Pointer 0 should return tokenA");
        // pointer now 1 (null element)
        Token second = parser0.getNextToken();
        assertNull(second, "Pointer 1 should return null (null element in list)");
        // pointer now 2
        Token third = parser0.getNextToken();
        assertSame(tokenB, third, "Pointer 2 should return tokenB");
        // pointer now 3 (exhausted)
        assertNull(parser0.getNextToken(), "Pointer 3 should return null (end of list)");
        // ---- pointer = 1 (starting directly at the null element) -------
        Parser<Object> parser1 = createParser(list, 1);
        Token startAtNull = parser1.getNextToken();
        assertNull(startAtNull, "Starting at index 1 should return null");
        // next should be tokenB
        Token afterNull = parser1.getNextToken();
        assertSame(tokenB, afterNull, "After null, should return tokenB");
        // finally null again
        assertNull(parser1.getNextToken(), "After tokenB pointer is exhausted -> null");
    }
}
