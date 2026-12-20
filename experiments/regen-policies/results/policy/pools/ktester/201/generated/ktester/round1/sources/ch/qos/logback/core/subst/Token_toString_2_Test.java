package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

// Mockito is not strictly needed here but kept from the template
@ExtendWith(MockitoExtension.class)
class Token_toString_2_Test {

    private Token tokenWithPayload;

    private Token tokenWithoutPayload;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a token with a non‑null payload
        tokenWithPayload = new Token(Token.Type.DEFAULT, "myPayload");
        // Initialise a token with a null payload
        tokenWithoutPayload = new Token(Token.Type.CURLY_LEFT, null);
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup references – not strictly required but keeps the pattern consistent
        tokenWithPayload = null;
        tokenWithoutPayload = null;
    }

    /**
     * Provides static tokens that have a {@code null} payload.
     * Expected format: {@code Token{type=TYPE}}.
     */
    private static Stream<Arguments> nullPayloadTokenProvider() {
        return Stream.of(arguments(Token.START_TOKEN, "Token{type=" + Token.Type.START + '}'), arguments(Token.CURLY_LEFT_TOKEN, "Token{type=" + Token.Type.CURLY_LEFT + '}'), arguments(Token.CURLY_RIGHT_TOKEN, "Token{type=" + Token.Type.CURLY_RIGHT + '}'), arguments(Token.DEFAULT_SEP_TOKEN, "Token{type=" + Token.Type.DEFAULT + '}'));
    }

    /**
     * Provides tokens with a non‑null payload (including edge‑cases such as empty strings,
     * special characters, newlines, long strings and Unicode).
     * Expected format: {@code Token{type=TYPE, payload='PAYLOAD'}}.
     */
    private static Stream<Arguments> nonNullPayloadTokenProvider() {
        return Stream.of(// Empty string payload
        arguments(new Token(Token.Type.START, ""), "Token{type=START, payload=''}"), // Typical non‑null payload
        arguments(new Token(Token.Type.DEFAULT, "abc"), "Token{type=DEFAULT, payload='abc'}"), // Payload containing a single quote
        arguments(new Token(Token.Type.CURLY_LEFT, "O'Reilly"), "Token{type=CURLY_LEFT, payload='O'Reilly'}"), // Payload containing a newline character
        arguments(new Token(Token.Type.CURLY_RIGHT, "line1\nline2"), "Token{type=CURLY_RIGHT, payload='line1\nline2'}"), // Very long payload (100 characters)
        arguments(new Token(Token.Type.DEFAULT, "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"), "Token{type=DEFAULT, payload='aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa'}"), // Unicode payload
        arguments(new Token(Token.Type.START, "こんにちは世界"), "Token{type=START, payload='こんにちは世界'}"));
    }

    @Test
    void toString_includesPayloadWhenNotNull() {
        // given – tokenWithPayload already created in @BeforeEach
        // when
        String result = tokenWithPayload.toString();
        // then
        String expectedStart = "Token{type=" + Token.Type.DEFAULT;
        assertTrue(result.startsWith(expectedStart), "Result should start with the token type");
        assertTrue(result.contains("payload='myPayload'"), "Result should contain the payload when it is not null");
        assertTrue(result.endsWith("}"), "Result should end with a closing brace");
    }

    @Test
    void toString_omitsPayloadWhenNull() {
        // given – tokenWithoutPayload already created in @BeforeEach
        // when
        String result = tokenWithoutPayload.toString();
        // then
        String expected = "Token{type=" + Token.Type.CURLY_LEFT + '}';
        assertEquals(expected, result, "When payload is null the string representation must not contain a payload field");
    }

    @Test
    void toString_ofStaticStartTokenMatchesExpected() {
        // given
        Token staticToken = Token.START_TOKEN;
        // when
        String result = staticToken.toString();
        // then
        String expected = "Token{type=" + Token.Type.START + '}';
        assertEquals(expected, result, "Static START_TOKEN should render without payload");
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("nullPayloadTokenProvider")
    void toString_omitsPayloadWhenNull_staticTokens(Token token, String expected) {
        // when
        String result = token.toString();
        // then
        assertEquals(expected, result, "Static token should render without a payload part");
    }

    @ParameterizedTest(name = "[{index}] {0} → {1}")
    @MethodSource("nonNullPayloadTokenProvider")
    void toString_includesPayloadWhenNotNull_dynamicTokens(Token token, String expected) {
        // when
        String result = token.toString();
        // then
        assertEquals(expected, result, "Token with non‑null payload should render the payload correctly");
    }
}
