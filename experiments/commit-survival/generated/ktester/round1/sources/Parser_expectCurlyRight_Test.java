package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import org.junit.jupiter.api.*;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.List;
import java.util.stream.Stream;

class Parser_expectCurlyRight_Test {

    private Parser parser;

    /**
     * A spy of {@link Parser} so that we can verify internal calls without altering behaviour.
     */
    private Parser parserSpy;

    @BeforeEach
    void setupBeforeEach() {
        // The parser does not need any real tokens for this method; an empty list suffices.
        Parser realParser = new Parser(new ArrayList<>());
        // initialise the plain parser used in some tests
        parser = realParser;
        parserSpy = Mockito.spy(realParser);
    }

    /**
     * Supplies tokens whose type is not {@code CURLY_RIGHT}.
     */
    private static Stream<Arguments> provideNonCurlyRightTokens() {
        return Stream.of(// any other non‑curly‑right token
        Arguments.of(new Token(Token.Type.CURLY_LEFT, "{")), // Using LITERAL again because Token.Type.COLON does not exist in this enum
        Arguments.of(new Token(Token.Type.LITERAL, "someText")), Arguments.of(new Token(Token.Type.LITERAL, ":")));
    }

    @Test
    void expectCurlyRight_withRightCurlyDoesNotThrow() {
        Token rightCurly = new Token(Token.Type.CURLY_RIGHT, "}");
        assertDoesNotThrow(() -> parserSpy.expectCurlyRight(rightCurly));
        // Verify that the null‑check helper was called exactly once with the correct parameters.
        Mockito.verify(parserSpy, Mockito.times(1)).expectNotNull(rightCurly, "}");
    }

    @Test
    void expectCurlyRight_withWrongTokenTypeThrowsScanException() {
        Token literal = new Token(Token.Type.LITERAL, "abc");
        ScanException thrown = assertThrows(ScanException.class, () -> parser.expectCurlyRight(literal));
        assertEquals("Expecting }", thrown.getMessage());
    }

    @Test
    void expectCurlyRight_withNullTokenThrowsScanException() {
        ScanException ex = assertThrows(ScanException.class, () -> parserSpy.expectCurlyRight(null));
        // According to the JSON spec the message should be exactly "Expecting }"
        assertEquals("Expecting }", ex.getMessage(), "Null token should trigger the same message as a wrong token type.");
        // Verify that expectNotNull was called with a null token.
        Mockito.verify(parserSpy, Mockito.times(1)).expectNotNull(null, "}");
    }

    /**
     * Parameterized failure cases where the token is not {@code CURLY_RIGHT}.
     */
    @ParameterizedTest(name = "[{index}] token={0}")
    @MethodSource("provideNonCurlyRightTokens")
    void expectCurlyRight_withInvalidTokenThrows(Token token) {
        ScanException ex = assertThrows(ScanException.class, () -> parserSpy.expectCurlyRight(token));
        assertEquals("Expecting }", ex.getMessage(), "The exception message must indicate the expected right curly brace.");
        // The null‑check helper should still be invoked before the type check.
        Mockito.verify(parserSpy, Mockito.times(1)).expectNotNull(token, "}");
    }
}
