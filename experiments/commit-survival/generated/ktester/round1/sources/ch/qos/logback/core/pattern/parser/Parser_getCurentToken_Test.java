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
     * Parser instance used in the tests.
     */
    private Parser<Object> parser;

    /**
     * A simple pattern that yields a predictable token list.
     */
    private static final String SIMPLE_PATTERN = "abc%msg";

    @BeforeEach
    void setupBeforeEach() throws ScanException {
        // Initialise a fresh parser for every test case using the simple pattern.
        parser = new Parser<>(SIMPLE_PATTERN);
        // Ensure the pointer starts at the beginning of the token list.
        parser.pointer = 0;
        // NOTE: we no longer replace the parser with a dummy instance – the
        // token list produced from SIMPLE_PATTERN is required for the
        // non‑parameterised tests.
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up – the parser does not hold external resources.
        parser = null;
    }

    /**
     * Helper to set the internal state of the parser via reflection.
     */
    private static void setParserState(Parser<?> parser, List<?> tokenList, int pointer) throws Exception {
        // tokenList field is final – reflection can still modify it for test purposes.
        Field tokenListField = Parser.class.getDeclaredField("tokenList");
        tokenListField.setAccessible(true);
        tokenListField.set(parser, tokenList);
        Field pointerField = Parser.class.getDeclaredField("pointer");
        pointerField.setAccessible(true);
        pointerField.setInt(parser, pointer);
    }

    /**
     * Creates a mock {@link Token} whose {@code getValue()} returns the supplied string.
     */
    private static Token mockToken(String value) {
        Token token = mock(Token.class);
        // lenient() prevents strict‑stubbing failures when the stub is not used.
        lenient().when(token.getValue()).thenReturn(value);
        return token;
    }

    /**
     * Empty token list → expect null.
     */
    static Stream<Arguments> emptyTokenListProvider() {
        return Stream.of(Arguments.of(Collections.emptyList(), 0, null));
    }

    /**
     * Normal token list with pointer at start → first token.
     */
    static Stream<Arguments> pointerAtStartProvider() {
        List<Token> tokens = List.of(mockToken("A"), mockToken("B"), mockToken("C"));
        return Stream.of(Arguments.of(tokens, 0, tokens.get(0)));
    }

    /**
     * Pointer in the middle of the list → correct token.
     */
    static Stream<Arguments> pointerInMiddleProvider() {
        List<Token> tokens = List.of(mockToken("X"), mockToken("Y"), mockToken("Z"));
        return Stream.of(Arguments.of(tokens, 2, tokens.get(2)));
    }

    /**
     * Pointer exactly at the end of the list → null.
     */
    static Stream<Arguments> pointerAtEndProvider() {
        List<Token> tokens = List.of(mockToken("1"), mockToken("2"));
        return Stream.of(Arguments.of(tokens, tokens.size(), null));
    }

    /**
     * Pointer beyond the end of the list → null.
     */
    static Stream<Arguments> pointerBeyondEndProvider() {
        List<Token> tokens = List.of(mockToken("alpha"), mockToken("beta"));
        return Stream.of(Arguments.of(tokens, 5, null));
    }

    /**
     * After calling {@code advanceTokenPointer()} once, the next token is returned.
     */
    static Stream<Arguments> afterAdvancingProvider() {
        List<Token> tokens = List.of(mockToken("first"), mockToken("second"), mockToken("third"));
        return Stream.of(Arguments.of(tokens, 0, 1, tokens.get(1)));
    }

    /**
     * Null token list → NullPointerException.
     */
    static Stream<Arguments> nullTokenListProvider() {
        return Stream.of(Arguments.of(null, 0, NullPointerException.class));
    }

    /**
     * Negative pointer → IndexOutOfBoundsException.
     */
    static Stream<Arguments> negativePointerProvider() {
        List<Token> tokens = List.of(mockToken("A"), mockToken("B"));
        return Stream.of(Arguments.of(tokens, -1, IndexOutOfBoundsException.class));
    }

    /**
     * Token list containing a non‑Token element → ClassCastException.
     */
    static Stream<Arguments> nonTokenElementProvider() {
        Token tokenX = mockToken("X");
        Token tokenY = mockToken("Y");
        List<Object> mixed = new ArrayList<>();
        mixed.add(tokenX);
        // illegal element
        mixed.add("notAToken");
        mixed.add(tokenY);
        return Stream.of(Arguments.of(mixed, 1, ClassCastException.class));
    }

    /**
     * The first token of the pattern {@code "abc%msg"} is the literal
     * token containing the text {@code "abc"}.
     */
    @Test
    void getCurrentToken_returnsFirstToken() {
        Token token = parser.getCurentToken();
        assertNotNull(token, "The first token should not be null");
        // The literal token's value is the raw string part of the pattern.
        assertEquals("abc", token.getValue().toString(), "The first token should represent the literal \"abc\"");
    }

    /**
     * After advancing the pointer once, the current token should be the
     * percent token (the '%' character that introduces a conversion word).
     */
    @Test
    void getCurrentToken_afterAdvance_returnsNextToken() {
        // Move the pointer past the first token (the literal "abc").
        parser.advanceTokenPointer();
        Token token = parser.getCurentToken();
        assertNotNull(token, "Token after advancing should not be null");
        assertEquals("%", token.getValue().toString(), "The token after the literal should be the percent sign");
    }

    /**
     * When the pointer is positioned beyond the last token, the method
     * must return {@code null}.
     */
    @Test
    void getCurrentToken_pointerBeyondEnd_returnsNull() {
        // Position the pointer exactly at the size of the token list.
        parser.pointer = parser.tokenList.size();
        Token token = parser.getCurentToken();
        assertNull(token, "Expected null when pointer is past the last token");
    }

    /**
     * Verify that successive calls without moving the pointer return the
     * same token instance (i.e. the method does not mutate internal state).
     */
    @Test
    void getCurrentToken_multipleCallsReturnSameToken() throws Exception {
        List<Token> tokens = List.of(mockToken("same"));
        setParserState(parser, tokens, 0);
        Token first = parser.getCurentToken();
        Token second = parser.getCurentToken();
        assertSame(first, second, "Repeated calls without moving the pointer must return the same instance.");
    }

    @ParameterizedTest(name = "[{index}] Empty token list, pointer={1}")
    @MethodSource("emptyTokenListProvider")
    void getCurentToken_whenTokenListIsEmpty_returnsNull(List<Token> tokenList, int pointer, Token expected) throws Exception {
        setParserState(parser, tokenList, pointer);
        assertNull(parser.getCurentToken(), "With an empty token list the method must return null.");
    }

    @ParameterizedTest(name = "[{index}] Pointer at start, expect first token")
    @MethodSource("pointerAtStartProvider")
    void getCurentToken_whenPointerAtStart_returnsFirstToken(List<Token> tokenList, int pointer, Token expected) throws Exception {
        setParserState(parser, tokenList, pointer);
        Token actual = parser.getCurentToken();
        assertNotNull(actual, "Token should not be null at start of list.");
        assertSame(expected, actual, "Returned token must be the first element.");
    }

    @ParameterizedTest(name = "[{index}] Pointer in middle, expect correct token")
    @MethodSource("pointerInMiddleProvider")
    void getCurentToken_whenPointerInMiddle_returnsCorrectToken(List<Token> tokenList, int pointer, Token expected) throws Exception {
        setParserState(parser, tokenList, pointer);
        Token actual = parser.getCurentToken();
        assertSame(expected, actual, "Returned token must match the element at the given pointer.");
    }

    @ParameterizedTest(name = "[{index}] Pointer at end, expect null")
    @MethodSource("pointerAtEndProvider")
    void getCurentToken_whenPointerAtEnd_returnsNull(List<Token> tokenList, int pointer, Token expected) throws Exception {
        setParserState(parser, tokenList, pointer);
        assertNull(parser.getCurentToken(), "When pointer equals list size the method must return null.");
    }

    @ParameterizedTest(name = "[{index}] Pointer beyond end, expect null")
    @MethodSource("pointerBeyondEndProvider")
    void getCurentToken_whenPointerBeyondEnd_returnsNull(List<Token> tokenList, int pointer, Token expected) throws Exception {
        setParserState(parser, tokenList, pointer);
        assertNull(parser.getCurentToken(), "Pointer greater than list size should safely return null.");
    }

    @ParameterizedTest(name = "[{index}] After advancing pointer, expect next token")
    @MethodSource("afterAdvancingProvider")
    void getCurentToken_afterAdvancingPointer_returnsNextToken(List<Token> tokenList, int startPointer, int advanceCalls, Token expected) throws Exception {
        setParserState(parser, tokenList, startPointer);
        // advance the pointer the requested number of times
        for (int i = 0; i < advanceCalls; i++) {
            parser.advanceTokenPointer();
        }
        Token actual = parser.getCurentToken();
        assertSame(expected, actual, "After advancing the pointer the method must return the next token.");
    }

    @ParameterizedTest(name = "[{index}] Null token list → NPE")
    @MethodSource("nullTokenListProvider")
    void getCurentToken_whenTokenListIsNull_throwsNullPointerException(List<Token> tokenList, int pointer, Class<? extends Throwable> expectedException) throws Exception {
        setParserState(parser, tokenList, pointer);
        assertThrows(expectedException, () -> parser.getCurentToken(), "Accessing a null tokenList must throw NullPointerException.");
    }

    @ParameterizedTest(name = "[{index}] Negative pointer → IndexOutOfBoundsException")
    @MethodSource("negativePointerProvider")
    void getCurentToken_whenPointerNegative_throwsIndexOutOfBoundsException(List<Token> tokenList, int pointer, Class<? extends Throwable> expectedException) throws Exception {
        setParserState(parser, tokenList, pointer);
        assertThrows(expectedException, () -> parser.getCurentToken(), "A negative pointer should cause IndexOutOfBoundsException.");
    }

    @ParameterizedTest(name = "[{index}] Non‑Token element in list → ClassCastException")
    @MethodSource("nonTokenElementProvider")
    void getCurentToken_whenTokenListContainsNonToken_throwsClassCastException(List<Object> tokenList, int pointer, Class<? extends Throwable> expectedException) throws Exception {
        // The field type is List<Token>, but we deliberately inject a mixed list.
        setParserState(parser, (List<?>) tokenList, pointer);
        assertThrows(expectedException, () -> parser.getCurentToken(), "Casting a non‑Token element should raise ClassCastException.");
    }
}
