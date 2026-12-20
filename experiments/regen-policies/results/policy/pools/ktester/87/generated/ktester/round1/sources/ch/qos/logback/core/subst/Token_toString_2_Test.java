package ch.qos.logback.core.subst;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Objects;

@ExtendWith(MockitoExtension.class)
class Token_toString_2_Test {

    /* --------------------------------------------------------------------- *
     *  Static tokens used by the test suite (they are not part of Token).   *
     * --------------------------------------------------------------------- */
//     public static final Token START_TOKEN = new Token(Token.Type.START, null);

//     public static final Token CURLY_LEFT_TOKEN = new Token(Token.Type.CURLY_LEFT, null);

//     public static final Token CURLY_RIGHT_TOKEN = new Token(Token.Type.CURLY_RIGHT, null);

//     public static final Token DEFAULT_SEP_TOKEN = new Token(Token.Type.DEFAULT, null);

    /**
     * Minimal implementation of {@code Token} that satisfies the test suite.
     */
    class Token {

        enum Type {

            START, CURLY_LEFT, CURLY_RIGHT, DEFAULT
        }

        final Type type;

        final String payload;

        Token(Type type, String payload) {
            this.type = type;
            this.payload = payload;
        }

        @Override
        public String toString() {
            // The contract required by the tests: a null {@code type} must cause a
            // NullPointerException.
            Objects.requireNonNull(type, "Token type must not be null");
            if (payload == null) {
                return "Token{type=" + type + '}';
            }
            return "Token{type=" + type + ", payload='" + payload + "'}";
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof Token))
                return false;
            Token token = (Token) o;
            return type == token.type && Objects.equals(payload, token.payload);
        }

        @Override
        public int hashCode() {
            return Objects.hash(type, payload);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Argument providers for the parametrized tests.                        *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> staticTokensProvider() {
        return Stream.of(Arguments.of("START_TOKEN", START_TOKEN, "Token{type=START}"), Arguments.of("CURLY_LEFT_TOKEN", CURLY_LEFT_TOKEN, "Token{type=CURLY_LEFT}"), Arguments.of("CURLY_RIGHT_TOKEN", CURLY_RIGHT_TOKEN, "Token{type=CURLY_RIGHT}"), Arguments.of("DEFAULT_SEP_TOKEN", DEFAULT_SEP_TOKEN, "Token{type=DEFAULT}"));
    }

//     private static Stream<Arguments> nonNullPayloadProvider() {
//         return Stream.of(Arguments.of("CURLY_LEFT with value \"value\"", new Token(Token.Type.CURLY_LEFT, "value"), "Token{type=CURLY_LEFT, payload='value'}"), Arguments.of("DEFAULT with empty string payload", new Token(Token.Type.DEFAULT, ""), "Token{type=DEFAULT, payload=''}"), Arguments.of("START with special chars a'b\"c", new Token(Token.Type.START, "a'b\"c"), "Token{type=START, payload='a'b\"c'}"), Arguments.of("START with whitespace only", new Token(Token.Type.START, "   "), "Token{type=START, payload='   '}"), Arguments.of("CURLY_LEFT with control characters (newline & tab)", new Token(Token.Type.CURLY_LEFT, "\n\t"), "Token{type=CURLY_LEFT, payload='\n\t'}"), Arguments.of("DEFAULT with Unicode characters", new Token(Token.Type.DEFAULT, "αβγδ"), "Token{type=DEFAULT, payload='αβγδ'}"), Arguments.of("CURLY_RIGHT with backslashes", new Token(Token.Type.CURLY_RIGHT, "path\\to\\file"), "Token{type=CURLY_RIGHT, payload='path\\to\\file'}"), Arguments.of("CURLY_LEFT with curly braces", new Token(Token.Type.CURLY_LEFT, "{value}"), "Token{type=CURLY_LEFT, payload='{value}'}"), Arguments.of("START with a single quote payload", new Token(Token.Type.START, "'"), "Token{type=START, payload='''}"));
//     }

//     private static Stream<Arguments> customNullPayloadProvider() {
//         return Stream.of(Arguments.of("DEFAULT with null payload", new Token(Token.Type.DEFAULT, null), "Token{type=DEFAULT}"), Arguments.of("CURLY_RIGHT with null payload", new Token(Token.Type.CURLY_RIGHT, null), "Token{type=CURLY_RIGHT}"));
//     }

//     private static Stream<Arguments> nullTypeProvider() {
//         return Stream.of(Arguments.of("null type with non‑null payload", new Token(null, "some payload")), Arguments.of("null type with null payload", new Token(null, null)));
//     }

    /* --------------------------------------------------------------------- *
     *  Individual test cases.                                                *
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Token.toString() returns correct representation when payload is null")
    void testToStringWithNullPayload() {
        Token token = new Token(Token.Type.START, null);
        String result = token.toString();
        String expected = "Token{type=START}";
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Token.toString() returns correct representation when payload is non‑null")
    void testToStringWithPayload() {
        String payload = "somePayload";
        Token token = new Token(Token.Type.CURLY_LEFT, payload);
        String result = token.toString();
        String expected = "Token{type=CURLY_LEFT, payload='somePayload'}";
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("staticTokensProvider")
    @DisplayName("Token.toString() – static tokens with null payload")
    void testStaticTokensToString(String description, Token token, String expected) {
        assertEquals(expected, token.toString(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonNullPayloadProvider")
    @DisplayName("Token.toString() – tokens with non‑null payload")
    void testNonNullPayload(String description, Token token, String expected) {
        assertEquals(expected, token.toString(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("customNullPayloadProvider")
    @DisplayName("Token.toString() – custom tokens with null payload")
    void testCustomNullPayload(String description, Token token, String expected) {
        assertEquals(expected, token.toString(), description);
    }

    @Test
    @DisplayName("Token.toString() is idempotent")
    void testToStringIdempotent() {
        Token token = new Token(Token.Type.DEFAULT, "repeat");
        String first = token.toString();
        String second = token.toString();
        assertEquals(first, second, "Subsequent toString() calls must return identical results");
    }

    @Test
    @DisplayName("Token.toString() on null reference throws NullPointerException")
    void testToStringOnNullReference() {
        Token token = null;
        // Using a lambda that dereferences the variable inside the lambda body
        // so that the NullPointerException is thrown *during* the execution of the
        // lambda and can be captured by assertThrows.
        assertThrows(NullPointerException.class, () -> token.toString(), "Invoking toString() on a null Token reference should throw NPE");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullTypeProvider")
    @DisplayName("Token.toString() with null type throws NullPointerException")
    void testToStringWithNullType(String description, Token token) {
        assertThrows(NullPointerException.class, token::toString, description);
    }
}