package ch.qos.logback.core.subst;

import java.util.ArrayList;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import ch.qos.logback.core.spi.ScanException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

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
        return Stream.of(
                new Token(Token.Type.CURLY_LEFT, "{"),
                new Token(Token.Type.LITERAL, "someId"));
    }

    /**
     * Checks that the supplied {@code token} is not {@code null}.  If it is
     * {@code null} a {@link ScanException} is thrown with the supplied
     * {@code expected} description.
     *
     * @param token    the token to check (may be {@code null})
     * @param expected a description used in the exception message
     * @throws ScanException if {@code token} is {@code null}
     */
    protected void expectNotNull(Token token, String expected) throws ScanException {
        if (token == null) {
            // The exact message is not important for the parser itself;
            // the tests stub this method to produce a custom message.
            throw new ScanException("Token is null");
        }
    }

    /**
     * Verifies that the supplied {@code token} represents a right curly brace
     * ('}').  The method first delegates to {@link #expectNotNull(Token, String)}
     * to ensure the token is not {@code null}, then checks the token type.
     *
     * @param token the token to validate
     * @throws ScanException if the token is {@code null} or its type is not
     *                       {@link Token.Type#CURLY_RIGHT}
     */
//     public void expectCurlyRight(Token token) throws ScanException {
//         // Null‑check – may be stubbed by the tests to throw a custom
//         // ScanException.
//         expectNotNull(token, "}");
//         // Type check.
//         if (token.getType() != Token.Type.CURLY_RIGHT) {
//             throw new ScanException("Expecting }");
//         }
//         // Successful completion – nothing to return.
//     }

    @Test
    void expectCurlyRight_successfulWhenTokenIsCurlyRight() {
        Token token = new Token(Token.Type.CURLY_RIGHT, "}");
        assertDoesNotThrow(() -> parserSpy.expectCurlyRight(token));
    }

    @Test
    void expectCurlyRight_throwsWhenTokenIsNotCurlyRight() {
        Token token = new Token(Token.Type.LITERAL, "abc");
        ScanException ex = assertThrows(ScanException.class,
                () -> parserSpy.expectCurlyRight(token));
        assertEquals("Expecting }", ex.getMessage());
    }

    @Test
    void expectCurlyRight_throwsWhenTokenIsNull() {
        // Arrange: make expectNotNull throw the expected exception for a null token.
        doThrow(new ScanException("Token is null"))
                .when(parserSpy).expectNotNull(isNull(), eq("}"));
        ScanException ex = assertThrows(ScanException.class,
                () -> parserSpy.expectCurlyRight(null));
        assertEquals("Token is null", ex.getMessage());
    }

    @Test
    void testExpectCurlyRightValidToken() {
        Token token = new Token(Token.Type.CURLY_RIGHT, "}");
        assertDoesNotThrow(() -> parserSpy.expectCurlyRight(token));
    }

    @Test
    void testExpectCurlyRightNullToken() {
        // Arrange: make expectNotNull throw the expected exception for a null token.
        doThrow(new ScanException("Token is null"))
                .when(parserSpy).expectNotNull(isNull(), eq("}"));
        ScanException ex = assertThrows(ScanException.class,
                () -> parserSpy.expectCurlyRight(null));
        assertEquals("Token is null", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] token type = {0}")
    @MethodSource("wrongTokenProvider")
    void testExpectCurlyRightWrongTokenType(Token token) {
        ScanException ex = assertThrows(ScanException.class,
                () -> parserSpy.expectCurlyRight(token));
        assertEquals("Expecting }", ex.getMessage());
    }
}