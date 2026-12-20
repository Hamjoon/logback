package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Parser_getCurentToken_Test {

    /**
     * Creates a {@link Parser} instance and injects the supplied {@code tokenList}
     * and {@code pointer} values via reflection.
     *
     * @param tokens  the list to be set as the parser's token list (may be {@code null})
     * @param pointer the pointer value to set
     * @return a ready‑to‑use parser
     */
    private Parser<Object> createParser(List<Token> tokens, int pointer) throws Exception {
        // The public constructor requires a non‑empty pattern string.
        // The actual pattern is irrelevant because we replace the token list via reflection.
        Parser<Object> parser = new Parser<>("dummy");
        // tokenList is declared as final; reflection can still modify it for testing purposes
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokens);
        // pointer is package‑private
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, pointer);
        return parser;
    }

    /**
     * Creates a mocked {@link Token} with the given type and value.
     *
     * @param type  token type identifier (e.g. {@code Token.LITERAL_TOKEN})
     * @param value token textual value
     * @return a Mockito mock behaving like a real token
     */
    private Token mockToken(int type, String value) {
        Token t = mock(Token.class);
        when(t.getType()).thenReturn(type);
        when(t.getValue()).thenReturn(value);
        return t;
    }

    static Stream<Arguments> withinBoundsProvider() {
        // case 1: single token, pointer 0
        Token t0 = mock(Token.class);
        List<Token> list1 = Collections.singletonList(t0);
        // case 2: two tokens, pointer 1 (second token)
        Token t1 = mock(Token.class);
        Token t2 = mock(Token.class);
        List<Token> list2 = new ArrayList<>();
        list2.add(t1);
        list2.add(t2);
        return Stream.of(Arguments.of(list1, 0, t0), Arguments.of(list2, 1, t2));
    }

    /**
     * The first token of a simple literal pattern should be returned.
     */
    @Test
    void firstTokenIsReturned() throws ScanException {
        // "hello" yields a single LITERAL token with value "hello"
        Parser<Object> parser = new Parser<>("hello");
        Token token = parser.getCurentToken();
        assertNotNull(token, "Token should not be null");
        // We cannot rely on the constant LITERAL_TOKEN, verify via value instead
        assertEquals("hello", token.getValue(), "Token value should match the pattern");
    }

    /**
     * When the pointer is positioned after the last token, {@code null}
     * must be returned.
     */
    @Test
    void returnsNullWhenPointerBeyondEnd() throws ScanException {
        Parser<Object> parser = new Parser<>("a%b");
        // advance pointer to the end of the token list
        while (parser.getCurentToken() != null) {
            parser.advanceTokenPointer();
        }
        // now pointer == tokenList.size()
        assertNull(parser.getCurentToken(), "Expected null when pointer is at the end");
    }

    /**
     * Multiple calls without moving the pointer must return the same token
     * instance.
     */
    @Test
    void repeatedCallsReturnSameToken() throws ScanException {
        Parser<Object> parser = new Parser<>("xyz");
        Token first = parser.getCurentToken();
        Token second = parser.getCurentToken();
        assertSame(first, second, "Repeated calls should return the same token object");
    }

    /**
     * After calling {@code advanceTokenPointer()} the next token should be
     * returned.
     */
    @Test
    void tokenChangesAfterAdvance() throws ScanException {
        // pattern contains a literal token followed by a simple keyword token
        Parser<Object> parser = new Parser<>("%msg");
        // first token is the '%' token
        Token first = parser.getCurentToken();
        assertEquals("%", first.getValue(), "First token should be the percent token");
        // move to the next token
        parser.advanceTokenPointer();
        Token second = parser.getCurentToken();
        // second token should be the keyword token with value "msg"
        assertEquals("msg", second.getValue(), "Keyword token value should be 'msg'");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] pointer={1}, size={2}")
    @MethodSource("withinBoundsProvider")
    void getCurentToken_withinBounds_returnsExpectedToken(List<Token> tokens, int pointer, Token expected) throws Exception {
        Parser<Object> parser = createParser(tokens, pointer);
        Token actual = parser.getCurentToken();
        assertSame(expected, actual, "The token returned should be the one at the supplied pointer");
    }

    // -----------------------------------------------------------------
    @Test
    void getCurentToken_pointerEqualsSize_returnsNull() throws Exception {
        Token a = mockToken(1, "a");
        Token b = mockToken(2, "b");
        Token c = mockToken(3, "c");
        // size = 3
        List<Token> tokens = List.of(a, b, c);
        // pointer == size
        Parser<Object> parser = createParser(tokens, 3);
        assertNull(parser.getCurentToken(), "When pointer equals size, null must be returned");
    }

    // -----------------------------------------------------------------
    @Test
    void getCurentToken_pointerGreaterThanSize_returnsNull() throws Exception {
        Token a = mockToken(1, "a");
        Token b = mockToken(2, "b");
        // size = 2
        List<Token> tokens = List.of(a, b);
        // pointer > size
        Parser<Object> parser = createParser(tokens, 5);
        assertNull(parser.getCurentToken(), "When pointer > size, null must be returned");
    }

    // -----------------------------------------------------------------
    @Test
    void getCurentToken_emptyTokenList_returnsNull() throws Exception {
        Parser<Object> parser = createParser(Collections.emptyList(), 0);
        assertNull(parser.getCurentToken(), "Empty token list should yield null");
    }

    // -----------------------------------------------------------------
    @Test
    void getCurentToken_negativePointer_throwsIndexOutOfBoundsException() throws Exception {
        Token dummy = mockToken(0, "dummy");
        Parser<Object> parser = createParser(Collections.singletonList(dummy), -1);
        // The method does not guard against negative indices; the cast triggers the exception
        assertThrows(IndexOutOfBoundsException.class, parser::getCurentToken, "Negative pointer should lead to IndexOutOfBoundsException");
    }

    // -----------------------------------------------------------------
    @Test
    void getCurentToken_afterAdvancingBeyondList_returnsNull() throws Exception {
        Token a = mockToken(1, "a");
        Token b = mockToken(2, "b");
        List<Token> tokens = List.of(a, b);
        Parser<Object> parser = createParser(tokens, 0);
        // advance three times: 0 -> 1 -> 2 -> 3
        parser.advanceTokenPointer();
        parser.advanceTokenPointer();
        parser.advanceTokenPointer();
        assertNull(parser.getCurentToken(), "Pointer beyond the list after advances should return null");
    }

    // -----------------------------------------------------------------
    @Test
    void getCurentToken_middleOfLargeList_returnsCorrectToken() throws Exception {
        List<Token> tokens = new ArrayList<>(100);
        for (int i = 0; i < 100; i++) {
            Token t = mockToken(i, "value-" + i);
            tokens.add(t);
        }
        // 50th element is index 49
        Token expected = tokens.get(49);
        Parser<Object> parser = createParser(tokens, 49);
        Token actual = parser.getCurentToken();
        assertSame(expected, actual, "The 50th token should be returned when pointer = 49");
    }

    // -----------------------------------------------------------------
    @Test
    void getCurentToken_nullTokenList_throwsNullPointerException() throws Exception {
        Parser<Object> parser = createParser(null, 0);
        assertThrows(NullPointerException.class, parser::getCurentToken, "Calling getCurentToken with a null tokenList should throw NPE");
    }

    // -----------------------------------------------------------------
    @Test
    void getCurentToken_nonTokenElement_throwsClassCastException() throws Exception {
        // Create a raw list containing a String; we suppress generic warnings
        @SuppressWarnings("unchecked")
        List rawList = new ArrayList<>();
        rawList.add("I am not a Token");
        Parser<Object> parser = createParser(rawList, 0);
        assertThrows(ClassCastException.class, parser::getCurentToken, "A non‑Token element should cause ClassCastException");
    }
}
