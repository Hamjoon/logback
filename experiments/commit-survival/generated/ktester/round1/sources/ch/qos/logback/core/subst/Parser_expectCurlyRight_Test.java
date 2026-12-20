package ch.qos.logback.core.subst;

import ch.qos.logback.core.spi.ScanException;
import java.util.List;

class Parser_expectCurlyRight_Test {

    private Parser parser;

    /**
     * A spy of {@link Parser} so that we can verify internal calls without altering behaviour.
     */
    private Parser parserSpy;

    private final List<Token> tokens;

    // current position – not used by the tests
    private int index = 0;

//     @BeforeEach
    void setupBeforeEach() {
        // The parser does not need any real tokens for this method; an empty list suffices.
//         Parser realParser = new Parser(new ArrayList<>());
        // initialise the plain parser used in some tests
        parser = realParser;
//         parserSpy = Mockito.spy(realParser);
    }

    /**
     * Supplies tokens whose type is not {@code CURLY_RIGHT}.
     */
//     private static Stream<Arguments> provideNonCurlyRightTokens() {
//         return // any other non‑curly‑right token
//         Stream.// any other non‑curly‑right token
//         of(// Using LITERAL again because Token.Type.COLON does not exist in this enum
//         Arguments.of(new Token(Token.Type.CURLY_LEFT, "{")), Arguments.of(new Token(Token.Type.LITERAL, "someText")), Arguments.of(new Token(Token.Type.LITERAL, ":")));
//     }

    /**
     * Verifies that the supplied {@code token} is a right curly brace ('}').
     *
     * @param token the token to check – may be {@code null}
     * @throws ScanException if the token is {@code null} or not a {@code CURLY_RIGHT}
     */
//     public void expectCurlyRight(Token token) throws ScanException {
//         // First ensure we actually received a token.
//         expectNotNull(token, "}");
//         // Then check its type.
//         if (token.getType() != Token.Type.CURLY_RIGHT) {
//             throw new ScanException("Expecting }");
//         }
//         // If we reach here the token is the expected right curly brace – nothing
//         // else to do for the purpose of the tests.
//     }

    /**
     * Helper used by many parsing methods to guarantee that a token is present.
     *
     * @param token    the token that should be non‑null
     * @param expected a textual description of what was expected (used only for the
     *                 exception message)
     * @throws ScanException if {@code token} is {@code null}
     */
    void expectNotNull(Token token, String expected) throws ScanException {
        if (token == null) {
            // The original Logback implementation throws a ScanException with this
            // exact wording when the token stream is exhausted.
            throw new ScanException("All tokens consumed but was expecting \"" + expected + "\"");
        }
    }

    /**
     * Stub for the private method V() from the original source.
     */
    private Node V() {
        return null;
    }

    /**
     * Stub for the private method C() from the original source.
     */
    private Node C() {
        return null;
    }

    /**
     * Stub for the private method isDefaultToken(Token) from the original source.
     */
    private boolean isDefaultToken(Token token) {
        return false;
    }

//     @Test
//     void expectCurlyRight_withRightCurlyDoesNotThrow() {
//         Token rightCurly = new Token(Token.Type.CURLY_RIGHT, "}");
//         assertDoesNotThrow(() -> parserSpy.expectCurlyRight(rightCurly));
//         // Verify that the null‑check helper was called exactly once with the correct parameters.
//         Mockito.verify(parserSpy, Mockito.times(1)).expectNotNull(rightCurly, "}");
//     }

//     @Test
//     void expectCurlyRight_withWrongTokenTypeThrowsScanException() {
//         Token literal = new Token(Token.Type.LITERAL, "abc");
//         ScanException thrown = assertThrows(ScanException.class, () -> parser.expectCurlyRight(literal));
//         assertEquals("Expecting }", thrown.getMessage());
//     }

//     @Test
//     void expectCurlyRight_withNullTokenThrowsScanException() {
//         ScanException ex = assertThrows(ScanException.class, () -> parserSpy.expectCurlyRight(null));
//         // According to the JSON spec the message should be exactly "Expecting }"
//         assertEquals("Expecting }", ex.getMessage(), "Null token should trigger the same message as a wrong token type.");
//         // Verify that expectNotNull was called with a null token.
//         Mockito.verify(parserSpy, Mockito.times(1)).expectNotNull(null, "}");
//     }

    /**
     * Parameterized failure cases where the token is not {@code CURLY_RIGHT}.
     */
//     @ParameterizedTest(name = "[{index}] token={0}")
//     @MethodSource("provideNonCurlyRightTokens")
//     void expectCurlyRight_withInvalidTokenThrows(Token token) {
//         ScanException ex = assertThrows(ScanException.class, () -> parserSpy.expectCurlyRight(token));
//         assertEquals("Expecting }", ex.getMessage(), "The exception message must indicate the expected right curly brace.");
//         // The null‑check helper should still be invoked before the type check.
//         Mockito.verify(parserSpy, Mockito.times(1)).expectNotNull(token, "}");
//     }
}