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

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a Parser with an empty token list – the list itself is not
        // used by expectNotNull, we only need a Parser instance.
        List<Token> emptyList = new ArrayList<>();
        parser = new Parser(emptyList);
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup necessary.
        parser = null;
    }

    /**
     * Supplies all test cases for {@link #expectNotNull_VariousScenarios}.
     *
     * <p>Each {@link Arguments} entry maps to one JSON case:</p>
     * <ul>
     *   <li>token – either {@code null} or a minimal non‑null {@link Token}</li>
     *   <li>expectedDesc – the string passed as the second argument (may be {@code null})</li>
     *   <li>shouldThrow – {@code true} when the method must throw</li>
     *   <li>messageSpec – the exact expected exception message, or a special marker
     *       {@code "LONG:"} for the 1000‑character stress test</li>
     * </ul>
     */
    private static Stream<Arguments> provideExpectNotNullCases() {
        // Helper to create a simple non‑null token (type/value are arbitrary but valid)
        Token nonNullToken = new Token(Token.Type.LITERAL, "payload");
        // Prefix used by the implementation when building the exception message
        String baseMsg = "All tokens consumed but was expecting ";
        return Stream.of(// ----- basic cases (already covered by the original test class) -----
        Arguments.of(null, "some token", true, baseMsg + "\"some token\""), Arguments.of(nonNullToken, "any", false, null), // ----- additional scenarios from the JSON matrix -----
        // expected = null
        Arguments.of(null, null, true, baseMsg + "\"null\""), // expected = empty string
        Arguments.of(null, "", true, baseMsg + "\"\""), // expected contains escaped quotes
        Arguments.of(null, "Token \"xyz\" not found", true, baseMsg + "\"Token \\\"xyz\\\" not found\""), // expected contains a variety of special characters
        Arguments.of(null, "Special chars !@#$%^&*()_+[]{}|;:',.<>?", true, baseMsg + "\"Special chars !@#$%^&*()_+[]{}|;:',.<>?\""), // very long expected string (1000 'a's)
        Arguments.of(null, "a".repeat(1000), true, // marker – actual check performed in the test method
        "LONG:"), // non‑null token with null expected – should NOT throw
        Arguments.of(nonNullToken, null, false, null), // non‑null token with empty expected – should NOT throw
        Arguments.of(nonNullToken, "", false, null), // non‑null token with whitespace in expected – should NOT throw
        Arguments.of(nonNullToken, "Random description with spaces and tabs\t", false, null), // ----- string edge cases -----
        // newline character
        Arguments.of(null, "\n", true, baseMsg + "\"\\n\""), // Unicode emoji
        Arguments.of(null, "😀", true, baseMsg + "\"😀\""), // backslash at the end (needs escaping in the expected message)
        Arguments.of(null, "backslash \\", true, baseMsg + "\"backslash \\\\\""), // string consisting only of spaces
        Arguments.of(null, "   ", true, baseMsg + "\"   \""), // string starting with a tab character
        Arguments.of(null, "\tTabbed", true, baseMsg + "\"\\tTabbed\""));
    }

    @Test
    @DisplayName("expectNotNull does not throw when token is non‑null")
    void expectNotNull_WithNonNullToken_DoesNotThrow() {
        // given
        Token token = new Token(Token.Type.LITERAL, "somePayload");
        String expectedDescription = "any description";
        // when / then
        assertDoesNotThrow(() -> parser.expectNotNull(token, expectedDescription));
    }

    @Test
    @DisplayName("expectNotNull throws IllegalArgumentException when token is null")
    void expectNotNull_WithNullToken_ThrowsIllegalArgumentException() {
        // given
        Token token = null;
        String expectedDescription = "}";
        // when
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> parser.expectNotNull(token, expectedDescription));
        // then
        assertTrue(thrown.getMessage().contains(expectedDescription), "Exception message should contain the expected token description");
    }

    /**
     * Parameterized test that iterates over all cases defined in the JSON matrix.
     *
     * @param token        the {@link Token} supplied to {@code expectNotNull}
     * @param expectedDesc the description string supplied to {@code expectNotNull}
     * @param shouldThrow  {@code true} if an {@link IllegalArgumentException} is expected
     * @param messageSpec  the exact expected message (or {@code null} when no exception)
     */
    @ParameterizedTest(name = "[{index}] token={0}, expected={1}")
    @MethodSource("provideExpectNotNullCases")
    void expectNotNull_VariousScenarios(Token token, String expectedDesc, boolean shouldThrow, String messageSpec) {
        if (shouldThrow) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> parser.expectNotNull(token, expectedDesc), "Method should throw IllegalArgumentException when token is null");
            // For the long‑string stress test we only check the prefix / suffix / length.
            if (messageSpec != null && messageSpec.startsWith("LONG:")) {
                String prefix = "All tokens consumed but was expecting \"";
                String longPayload = "a".repeat(1000);
                String expectedMessage = prefix + longPayload + "\"";
                assertEquals(expectedMessage, ex.getMessage(), "Exception message must contain the full 1000‑character payload");
            } else {
                assertEquals(messageSpec, ex.getMessage(), "Exception message does not match the expected format");
            }
        } else {
            assertDoesNotThrow(() -> parser.expectNotNull(token, expectedDesc), "Method must not throw when token is non‑null, regardless of the expected description");
        }
    }
}
