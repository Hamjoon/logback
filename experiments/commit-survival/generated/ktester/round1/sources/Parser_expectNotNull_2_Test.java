package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Parser_expectNotNull_2_Test {

    private Parser parser;

    private Token nonNullToken;

    @BeforeEach
    void setupBeforeEach() {
        // The parser needs a token list, but the list content is irrelevant for
        // the expectNotNull tests, so we provide an empty list.
        List<Token> tokenList = new ArrayList<>();
        parser = new Parser(tokenList);
        // Create a simple, non‑null token that can be passed to the method.
        // The concrete Token.Type values are part of the library; using LITERAL
        // (which exists in the production code) is sufficient for the test.
        nonNullToken = new Token(Token.Type.LITERAL, "dummy");
    }

    /**
     * Supplies the exhaustive set of test cases described in the JSON document.
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideExpectNotNullCases() {
        // Helper token used for all “non‑null” scenarios.
        Token dummyToken = new Token(Token.Type.LITERAL, "dummy");
        return Stream.of(// 1. token null, expected = "literal"
        Arguments.of(null, "literal", true, "All tokens consumed but was expecting \"literal\""), // 2. token non‑null, expected = "any description"
        Arguments.of(dummyToken, "any description", false, null), // 3. token null, expected = null
        Arguments.of(null, null, true, "All tokens consumed but was expecting \"null\""), // 4. token non‑null, expected = empty string
        Arguments.of(dummyToken, "", false, null), // 5. token null, expected = empty string
        Arguments.of(null, "", true, "All tokens consumed but was expecting \"\""), // 6. token null, expected = three spaces
        Arguments.of(null, "   ", true, "All tokens consumed but was expecting \"   \""), // 7. token null, expected contains embedded quotes
        Arguments.of(null, "foo \"bar\" baz", true, "All tokens consumed but was expecting \"foo \\\"bar\\\" baz\""), // 8. token null, expected contains a newline
        Arguments.of(null, "line1\nline2", true, "All tokens consumed but was expecting \"line1\nline2\""), // 9. token non‑null, expected = null (should not throw)
        Arguments.of(dummyToken, null, false, null), // 10. token non‑null, expected = very long string (truncated in JSON)
        //    The content of the long string is irrelevant for the behaviour;
        //    we simply verify that no exception is thrown.
        Arguments.of(dummyToken, // generate a long string programmatically
        "a".repeat(2000), false, null));
    }

    @Test
    void expectNotNull_throwsIllegalArgumentException_whenTokenIsNull() {
        String expectedMessage = "All tokens consumed but was expecting \"myToken\"";
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> parser.expectNotNull(null, "myToken"));
        assertEquals(expectedMessage, thrown.getMessage());
    }

    @Test
    void expectNotNull_doesNotThrow_whenTokenIsNotNull() {
        Token nonNullToken = new Token(Token.Type.LITERAL, "dummy");
        assertDoesNotThrow(() -> parser.expectNotNull(nonNullToken, "any"));
    }

    /**
     * Parameterized test that exercises all JSON‑derived cases.
     *
     * @param token          the token to pass (null or a dummy non‑null token)
     * @param expectedDesc   the description string supplied to the method (may be null)
     * @param shouldThrow    true if an IllegalArgumentException is expected
     * @param expectedMessage the exact exception message when {@code shouldThrow} is true
     */
    @ParameterizedTest(name = "[{index}] token={0}, expected=\"{1}\"")
    @MethodSource("provideExpectNotNullCases")
    void expectNotNull_parameterized(Token token, String expectedDesc, boolean shouldThrow, String expectedMessage) {
        if (shouldThrow) {
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> parser.expectNotNull(token, expectedDesc));
            assertEquals(expectedMessage, thrown.getMessage(), "Exception message should match the expected one");
        } else {
            assertDoesNotThrow(() -> parser.expectNotNull(token, expectedDesc), "Method should not throw when token is non‑null");
        }
    }
}
