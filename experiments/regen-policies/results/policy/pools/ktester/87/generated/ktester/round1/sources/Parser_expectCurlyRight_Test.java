package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Parser_expectCurlyRight_Test {

    /**
     * Spy of the class under test – created for each test method.
     */
    private Parser parserSpy;

    @BeforeEach
    void setupBeforeEach() {
        // The parser needs a token list, but the list is irrelevant for the
        // expectCurlyRight tests, so we pass an empty one.
        Parser realParser = new Parser(new ArrayList<>());
        parserSpy = spy(realParser);
        // By default, let expectNotNull behave as a no‑op (i.e. assume the
        // token is not null).  Individual tests can override this behaviour.
        doNothing().when(parserSpy).expectNotNull(any(), anyString());
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid interaction leakage between tests.
        reset(parserSpy);
    }

    /**
     * Supplies tokens of types that are not {@code CURLY_RIGHT}.
     */
    private static Stream<Token> wrongTokenProvider() {
        // Use token types that exist but are different from CURLY_RIGHT.
        return Stream.of(new Token(Token.Type.CURLY_LEFT, "{"), new Token(Token.Type.LITERAL, "someId"));
    }

    /**
     * When the token is a right curly brace, the method should complete
     * without throwing any exception.
     */
    @Test
    void expectCurlyRight_successfulWhenTokenIsCurlyRight() {
        Token token = new Token(Token.Type.CURLY_RIGHT, "}");
        assertDoesNotThrow(() -> parserSpy.expectCurlyRight(token));
    }

    /**
     * When the token type is not {@code CURLY_RIGHT}, a {@link ScanException}
     * with the message "Expecting }" must be thrown.
     */
    @Test
    void expectCurlyRight_throwsWhenTokenIsNotCurlyRight() {
        Token token = new Token(Token.Type.LITERAL, "abc");
        ScanException ex = assertThrows(ScanException.class, () -> parserSpy.expectCurlyRight(token));
        assertEquals("Expecting }", ex.getMessage());
    }

    /**
     * When the supplied token is {@code null}, the delegated null‑check
     * should cause a {@link ScanException}.  We stub {@code expectNotNull}
     * to throw the exception to avoid depending on its internal implementation.
     */
    @Test
    void expectCurlyRight_throwsWhenTokenIsNull() {
        // Arrange: make expectNotNull throw the expected exception for a null token.
        doThrow(new ScanException("Token is null")).when(parserSpy).expectNotNull(isNull(), eq("}"));
        ScanException ex = assertThrows(ScanException.class, () -> parserSpy.expectCurlyRight(null));
        assertEquals("Token is null", ex.getMessage());
    }

    /**
     * Group: testExpectCurlyRightValidToken
     *
     * <p>When a non‑null token whose type is {@code CURLY_RIGHT} is supplied,
     * {@code expectCurlyRight} should complete normally without throwing any
     * exception.</p>
     */
    @Test
    void testExpectCurlyRightValidToken() {
        Token token = new Token(Token.Type.CURLY_RIGHT, "}");
        assertDoesNotThrow(() -> parserSpy.expectCurlyRight(token));
    }

    /**
     * Group: testExpectCurlyRightNullToken
     *
     * <p>When a {@code null} token is supplied, the delegated {@code expectNotNull}
     * should raise a {@link ScanException}. We stub {@code expectNotNull} to
     * throw the exception to keep the test independent of its internal logic.</p>
     */
    @Test
    void testExpectCurlyRightNullToken() {
        // Arrange: make expectNotNull throw the expected exception for a null token.
        doThrow(new ScanException("Token is null")).when(parserSpy).expectNotNull(isNull(), eq("}"));
        ScanException ex = assertThrows(ScanException.class, () -> parserSpy.expectCurlyRight(null));
        assertEquals("Token is null", ex.getMessage());
    }

    /**
     * Group: testExpectCurlyRightWrongTokenType
     *
     * <p>When a non‑null token whose type is not {@code CURLY_RIGHT} is supplied,
     * {@code expectCurlyRight} must throw a {@link ScanException} with the
     * message {@code "Expecting }"}.</p>
     *
     * @param token token whose type is not {@code CURLY_RIGHT}
     */
    @ParameterizedTest(name = "[{index}] token type = {0}")
    @MethodSource("wrongTokenProvider")
    void testExpectCurlyRightWrongTokenType(Token token) {
        ScanException ex = assertThrows(ScanException.class, () -> parserSpy.expectCurlyRight(token));
        assertEquals("Expecting }", ex.getMessage());
    }
}
