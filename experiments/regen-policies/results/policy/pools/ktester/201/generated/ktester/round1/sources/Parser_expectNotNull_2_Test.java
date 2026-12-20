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
        // Initialise a Parser with an empty token list – the list content is irrelevant
        // for the expectNotNull method because we pass the Token directly.
        List<Token> tokenList = new ArrayList<>();
        parser = new Parser(tokenList);
    }

    /**
     * Supplies the arguments for {@link #testExpectNotNull(Token, String, boolean, String, String)}.
     */
    private static Stream<Arguments> expectNotNullProvider() {
        // Helper to build the expected message fragment.
        java.util.function.BiFunction<String, String, String> msg = (exp, dummy) -> "All tokens consumed but was expecting \"" + exp + "\"";
        return Stream.of(// 1. Non‑null token → no exception.
        Arguments.of(new Token(Token.Type.LITERAL, "sample"), "any literal", false, null, "Non‑null token should not throw"), // 2. Null token, regular expected string.
        Arguments.of(null, "literal", true, msg.apply("literal", null), "Null token with regular expected string"), // 3. Null token, empty expected string.
        Arguments.of(null, "", true, msg.apply("", null), "Null token with empty expected string"), // 4. Null token, expected parameter itself is null.
        Arguments.of(null, null, true, // String concatenation yields "null"
        msg.apply("null", null), "Null token with null expected parameter"), // 5. Null token, complex expected string containing special characters.
        Arguments.of(null, "Special chars: \n \t \" \\", true, msg.apply("Special chars: \n \t \" \\", null), "Null token with complex expected string"));
    }

    @Test
    void expectNotNull_withNonNullToken_doesNotThrow() {
        // given
        Token token = new Token(Token.Type.LITERAL, "somePayload");
        String expected = "anyString";
        // when / then
        assertDoesNotThrow(() -> parser.expectNotNull(token, expected));
    }

    @Test
    void expectNotNull_withNullToken_throwsIllegalArgumentException() {
        // given
        Token token = null;
        String expected = "}";
        String expectedMessagePart = "All tokens consumed but was expecting \"" + expected + "\"";
        // when
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> parser.expectNotNull(token, expected));
        // then
        assertTrue(thrown.getMessage().contains(expectedMessagePart), "Exception message should contain the expected description");
    }

    /**
     * Parameterized test that iterates over all JSON‑defined cases.
     *
     * @param token          the {@link Token} instance (or {@code null})
     * @param expected       the expected description string (may be {@code null})
     * @param shouldThrow    whether an {@link IllegalArgumentException} is expected
     * @param messagePart    the fragment that must appear in the exception message
     * @param caseDesc       textual description of the scenario (used for test readability)
     */
    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("expectNotNullProvider")
    void testExpectNotNull(Token token, String expected, boolean shouldThrow, String messagePart, String caseDesc) {
        if (!shouldThrow) {
            // The method should complete silently.
            assertDoesNotThrow(() -> parser.expectNotNull(token, expected));
        } else {
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> parser.expectNotNull(token, expected));
            // Verify that the message contains the expected fragment.
            assertTrue(thrown.getMessage().contains(messagePart), () -> "Exception message [" + thrown.getMessage() + "] does not contain expected part [" + messagePart + "]");
        }
    }
}
