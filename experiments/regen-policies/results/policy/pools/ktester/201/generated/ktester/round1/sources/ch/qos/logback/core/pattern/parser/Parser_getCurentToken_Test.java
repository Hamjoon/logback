package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.util.*;
import ch.qos.logback.core.spi.ScanException;

@ExtendWith(MockitoExtension.class)
class Parser_getCurentToken_Test {

    /**
     * The parser instance used by the tests.
     */
    private Parser<Object> parser;

    /**
     * A simple pattern that yields a single literal token.
     */
    private static final String SIMPLE_PATTERN = "hello";

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Initialise a fresh parser for every test case.
        parser = new Parser<>("dummy");
        // By default initialise with an empty token list – individual tests will replace it.
        setTokenList(parser, new ArrayList<>());
        setPointer(parser, 0);
    }

    @AfterEach
    void teardownAfterEach() {
        parser = null;
    }

    /**
     * Helper to set the {@code tokenList} field via reflection (the field is {@code final}).
     */
    private static void setTokenList(Parser<?> parser, List<Token> list) throws Exception {
        try {
            Field tokenListField = Parser.class.getDeclaredField("tokenList");
            tokenListField.setAccessible(true);
            tokenListField.set(parser, list);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Helper to set the {@code pointer} field directly (package‑private).
     */
    private static void setPointer(Parser<?> parser, int value) {
        parser.pointer = value;
    }

    /**
     * Verify that {@code getCurentToken()} returns the token located at the current
     * pointer when the pointer is within the bounds of {@code tokenList}.
     */
    @Test
    void getCurrentTokenWhenPointerInRange_returnsToken() {
        // Act
        Token token = parser.getCurentToken();
        // Assert
        Assertions.assertNotNull(token, "Token should not be null when pointer is inside the list");
    }

    /**
     * Verify that {@code getCurentToken()} returns {@code null} when the pointer is
     * positioned after the last token.
     */
    @Test
    void getCurrentTokenWhenPointerOutOfRange_returnsNull() {
        // Arrange: move the pointer past the last token.
        parser.pointer = parser.tokenList.size();
        // Act
        Token token = parser.getCurentToken();
        // Assert
        Assertions.assertNull(token, "Token should be null when pointer is beyond the token list");
    }

    /**
     * Verify that successive calls to {@code getCurentToken()} do not advance the pointer.
     * This ensures the method is read‑only with respect to the parser state.
     */
    @Test
    void getCurrentTokenDoesNotAdvancePointer() throws Exception {
        // Arrange: list with two tokens, pointer = 0
        List<Token> tokens = Arrays.asList(Mockito.mock(Token.class), Mockito.mock(Token.class));
        setTokenList(parser, tokens);
        setPointer(parser, 0);
        // Act
        Token first = parser.getCurentToken();
        Token second = parser.getCurentToken();
        // Assert
        Assertions.assertSame(first, second, "Repeated calls must return the same instance");
        Assertions.assertEquals(0, parser.pointer, "Method must not modify the pointer");
    }

    @Test
    void getCurrentToken_pointerAtZero_returnsFirstToken() throws Exception {
        List<Token> tokens = Arrays.asList(Mockito.mock(Token.class), Mockito.mock(Token.class), Mockito.mock(Token.class));
        setTokenList(parser, tokens);
        setPointer(parser, 0);
        Token token = parser.getCurentToken();
        Assertions.assertSame(tokens.get(0), token, "When pointer = 0 the method should return the first token");
    }

    @Test
    void getCurrentToken_pointerAtTwo_returnsThirdToken() throws Exception {
        List<Token> tokens = Arrays.asList(Mockito.mock(Token.class), Mockito.mock(Token.class), Mockito.mock(Token.class), Mockito.mock(Token.class), Mockito.mock(Token.class));
        setTokenList(parser, tokens);
        setPointer(parser, 2);
        Token token = parser.getCurentToken();
        Assertions.assertSame(tokens.get(2), token, "When pointer = 2 the method should return the token at index 2");
    }

    @Test
    void getCurrentToken_pointerAtMiddle_returnsMiddleToken() throws Exception {
        List<Token> tokens = Arrays.asList(Mockito.mock(Token.class), Mockito.mock(Token.class), Mockito.mock(Token.class));
        setTokenList(parser, tokens);
        setPointer(parser, 1);
        Token token = parser.getCurentToken();
        Assertions.assertSame(tokens.get(1), token, "Pointer set to the middle element should return that token");
    }

    @Test
    void getCurrentToken_pointerAtLastElement_returnsLastToken() throws Exception {
        List<Token> tokens = Arrays.asList(Mockito.mock(Token.class), Mockito.mock(Token.class), Mockito.mock(Token.class), Mockito.mock(Token.class), Mockito.mock(Token.class));
        setTokenList(parser, tokens);
        setPointer(parser, 4);
        Token token = parser.getCurentToken();
        Assertions.assertSame(tokens.get(4), token, "When pointer points to the last element it should be returned");
    }

    @Test
    void getCurrentToken_emptyTokenList_returnsNull() throws Exception {
        setTokenList(parser, Collections.emptyList());
        setPointer(parser, 0);
        Token token = parser.getCurentToken();
        Assertions.assertNull(token, "Empty token list must yield null regardless of pointer");
    }

    @Test
    void getCurrentToken_pointerEqualsSize_returnsNull() throws Exception {
        List<Token> tokens = Arrays.asList(Mockito.mock(Token.class), Mockito.mock(Token.class), Mockito.mock(Token.class));
        setTokenList(parser, tokens);
        setPointer(parser, tokens.size());
        Token token = parser.getCurentToken();
        Assertions.assertNull(token, "Pointer equal to list size should return null");
    }

    @Test
    void getCurrentToken_pointerBeyondSize_returnsNull() throws Exception {
        List<Token> tokens = Arrays.asList(Mockito.mock(Token.class), Mockito.mock(Token.class));
        setTokenList(parser, tokens);
        setPointer(parser, tokens.size() + 5);
        Token token = parser.getCurentToken();
        Assertions.assertNull(token, "Pointer far beyond size must safely return null");
    }

    @Test
    void getCurrentToken_tokenAtPointerIsNull_returnsNull() throws Exception {
        List<Token> tokens = Arrays.asList(Mockito.mock(Token.class), null, Mockito.mock(Token.class));
        setTokenList(parser, tokens);
        setPointer(parser, 1);
        Token token = parser.getCurentToken();
        Assertions.assertNull(token, "If the element itself is null the method should return null");
    }

    @Test
    void getCurrentToken_singleNullElement_returnsNull() throws Exception {
        List<Token> tokens = Collections.singletonList(null);
        setTokenList(parser, tokens);
        setPointer(parser, 0);
        Token token = parser.getCurentToken();
        Assertions.assertNull(token, "A list containing only null should yield null");
    }

    @Test
    void getCurrentToken_negativePointer_throwsIndexOutOfBoundsException() throws Exception {
        List<Token> tokens = Arrays.asList(Mockito.mock(Token.class), Mockito.mock(Token.class), Mockito.mock(Token.class));
        setTokenList(parser, tokens);
        setPointer(parser, -1);
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> parser.getCurentToken(), "Negative pointer should cause IndexOutOfBoundsException");
    }

    @Test
    void getCurrentToken_farNegativePointer_throwsIndexOutOfBoundsException() throws Exception {
        List<Token> tokens = Arrays.asList(Mockito.mock(Token.class), Mockito.mock(Token.class), Mockito.mock(Token.class));
        setTokenList(parser, tokens);
        setPointer(parser, -100);
        Assertions.assertThrows(IndexOutOfBoundsException.class, () -> parser.getCurentToken(), "A large negative pointer must throw IndexOutOfBoundsException");
    }

    @Test
    void getCurrentToken_nullTokenList_throwsNullPointerException() throws Exception {
        setTokenList(parser, null);
        setPointer(parser, 0);
        Assertions.assertThrows(NullPointerException.class, () -> parser.getCurentToken(), "Null tokenList should cause NullPointerException");
    }

    @Test
    void getCurrentToken_nonTokenElement_throwsClassCastException() throws Exception {
        List rawList = new ArrayList();
        rawList.add("I am not a Token");
        @SuppressWarnings("unchecked")
        List<Token> brokenList = rawList;
        setTokenList(parser, brokenList);
        setPointer(parser, 0);
        Assertions.assertThrows(ClassCastException.class, () -> parser.getCurentToken(), "A non‑Token element should trigger ClassCastException");
    }
}
