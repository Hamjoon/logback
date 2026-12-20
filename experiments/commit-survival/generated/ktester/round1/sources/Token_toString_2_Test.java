package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Token_toString_2_Test {

    private static Stream<Arguments> payloadHandlingProvider() {
        return Stream.of(// payload null, non‑null type
        Arguments.of(Token.Type.START, null, "Token{type=START}", "When payload is null and type is a non‑null enum, payload part is omitted."), // payload non‑null, non‑null type
        Arguments.of(Token.Type.START, "value123", "Token{type=START, payload='value123'}", "When payload is a non‑null string and type is non‑null, both are displayed."), // both null
        Arguments.of(null, null, "Token{type=null}", "When both type and payload are null, only the null type is shown."), // null type, non‑null payload
        Arguments.of(null, "empty", "Token{type=null, payload='empty'}", "When type is null but payload is non‑null, payload is rendered after null type."), // empty string payload
        Arguments.of(Token.Type.CURLY_LEFT, "", "Token{type=CURLY_LEFT, payload=''}", "Edge case: empty string payload should be displayed as empty quotes."));
    }

    private static Stream<Arguments> enumTypesProvider() {
        return Stream.of(// CURLY_RIGHT, payload null
        Arguments.of(Token.Type.CURLY_RIGHT, null, "Token{type=CURLY_RIGHT}", "CURLY_RIGHT with null payload should omit payload part."), // DEFAULT, payload null
        Arguments.of(Token.Type.DEFAULT, null, "Token{type=DEFAULT}", "DEFAULT with null payload should render only the type."), // DEFAULT, payload non‑null
        Arguments.of(Token.Type.DEFAULT, "def", "Token{type=DEFAULT, payload='def'}", "DEFAULT with non‑null payload should display both fields."));
    }

    @Test
    void toString_returnsCorrectRepresentation_whenPayloadIsNull() {
        // given
        Token token = new Token(Token.Type.START, null);
        // when
        String result = token.toString();
        // then
        assertEquals("Token{type=START}", result);
    }

    @Test
    void toString_returnsCorrectRepresentation_whenPayloadIsNotNull() {
        // given
        String payload = "myPayload";
        Token token = new Token(Token.Type.CURLY_LEFT, payload);
        // when
        String result = token.toString();
        // then
        assertEquals("Token{type=CURly_LEFT, payload='myPayload'}".replace("CURly_LEFT", "CURLY_LEFT"), result);
        // The expected string according to the implementation:
        // "Token{type=CURLY_LEFT, payload='myPayload'}"
        assertEquals("Token{type=CURLY_LEFT, payload='myPayload'}", result);
    }

    /**
     * Test cases that focus on how {@code payload} influences the string
     * representation, including edge cases where {@code type} may also be null.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("payloadHandlingProvider")
    void toString_payloadHandling(Token.Type type, String payload, String expected, String description) {
        // given
        Token token = new Token(type, payload);
        // when
        String actual = token.toString();
        // then
        assertEquals(expected, actual, description);
    }

    /**
     * Test cases that verify the correct rendering of each {@link Token.Type}
     * constant when the payload is null or non‑null.
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("enumTypesProvider")
    void toString_variousEnumTypes(Token.Type type, String payload, String expected, String description) {
        // given
        Token token = new Token(type, payload);
        // when
        String actual = token.toString();
        // then
        assertEquals(expected, actual, description);
    }
}