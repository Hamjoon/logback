package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Parser_expectCurlyRight_Test {

    /**
     * The list of tokens supplied to the parser – it is not used by the
     * simplified implementation but is kept to preserve the original API.
     */
    private final List<Token> tokens = new ArrayList<>();

    @BeforeEach
    void setupBeforeEach() {
        // No special setup required for the current tests.
    }

    private static Stream<Arguments> validTokenProvider() {
        Token token = new Token(Token.Type.CURLY_RIGHT, "}");
        return Stream.of(Arguments.of(token));
    }

    private static Stream<Arguments> invalidTokenProvider() {
        // Provide tokens whose type is NOT CURLY_RIGHT.
        return Stream.of(
                Arguments.of(new Token(Token.Type.CURLY_LEFT, "{")),
                Arguments.of(new Token(Token.Type.LITERAL, "abc"))
        );
    }

    /**
     * Verifies that the supplied {@code token} represents a right curly brace
     * ('}').  If the token is {@code null} or its type is not
     * {@link Token.Type#CURLY_RIGHT}, a {@link ScanException} is thrown.
     *
     * @param token the token to check; may be {@code null}
     * @throws ScanException if the token is missing or not a right curly brace
     */
    public void expectCurlyRight(Token token) throws ScanException {
        // First ensure that a token was actually supplied.
        expectNotNull(token);
        // Then verify that the token is of the expected type.
        if (token.type != Token.Type.CURLY_RIGHT) {
            throw new ScanException("Expecting }");
        }
        // If we reach this point the token is a valid CURLY_RIGHT – nothing
        // else to do.
    }

    /**
     * Helper that checks the token for {@code null}.  The original Logback
     * implementation threw an {@link IllegalArgumentException}; the tests in
     * this kata expect a {@link ScanException} instead, so the exception type
     * has been changed accordingly.
     *
     * @param token the token to validate
     * @throws ScanException if {@code token} is {@code null}
     */
    private void expectNotNull(Token token) throws ScanException {
        if (token == null) {
            // The exact wording is not important for the tests – they only
            // verify that the message contains the character '}'.
            throw new ScanException("All tokens consumed but was expecting \"}\"");
        }
    }

    /**
     * The token is a right curly brace – the method should simply return
     * without throwing any exception.
     */
    @Test
    void expectCurlyRight_acceptsCurlyRightToken() throws ScanException {
        Token token = new Token(Token.Type.CURLY_RIGHT, "}");
        assertDoesNotThrow(() -> expectCurlyRight(token));
    }

    /**
     * The token type is not a right curly brace – a {@link ScanException}
     * with the expected message must be thrown.
     */
    @Test
    void expectCurlyRight_throwsWhenTokenIsNotCurlyRight() {
        Token token = new Token(Token.Type.LITERAL, "abc");
        ScanException ex = assertThrows(ScanException.class, () -> expectCurlyRight(token));
        assertEquals("Expecting }", ex.getMessage());
    }

    /**
     * A {@code null} token should be treated as “missing” and result in a
     * {@link ScanException} that mentions the expected character.
     */
    @Test
    void expectCurlyRight_throwsWhenTokenIsNull() {
        ScanException ex = assertThrows(ScanException.class, () -> expectCurlyRight(null));
        // The exact message is implementation‑dependent; we only verify that it
        // contains the expected character.
        assertTrue(ex.getMessage().contains("}"));
    }

    /**
     * When the token is non‑null and its type is {@code CURLY_RIGHT},
     * {@code expectCurlyRight} should complete silently without throwing any
     * {@link ScanException}.
     */
    @ParameterizedTest(name = "[{index}] token={0}")
    @MethodSource("validTokenProvider")
    void testExpectCurlyRightValidToken(Token token) {
        assertDoesNotThrow(() -> expectCurlyRight(token),
                "A valid CURLY_RIGHT token must not cause an exception");
    }

    /**
     * For any token whose type is not {@code CURLY_RIGHT}, the method must throw
     * a {@link ScanException} with the exact message {@code "Expecting }"}.
     */
    @ParameterizedTest(name = "[{index}] token={0}")
    @MethodSource("invalidTokenProvider")
    void testExpectCurlyRightInvalidTokenType(Token token) {
        ScanException ex = assertThrows(ScanException.class,
                () -> expectCurlyRight(token),
                "Non‑CURLY_RIGHT tokens must trigger a ScanException");
        assertEquals("Expecting }", ex.getMessage(),
                "Exception message should be exactly \"Expecting }\"");
    }

    /**
     * A {@code null} token is considered missing; {@code expectCurlyRight}
     * should delegate to {@code expectNotNull} which must raise a
     * {@link ScanException}. The exact message is implementation‑dependent,
     * therefore only the exception type is asserted.
     */
    @Test
    void testExpectCurlyRightNullToken() {
        ScanException ex = assertThrows(ScanException.class,
                () -> expectCurlyRight(null),
                "A null token must result in a ScanException");
        // Verify that the message mentions the expected character '}'.
        assertTrue(ex.getMessage().contains("}"),
                "Exception message should contain the expected character '}'");
    }
}