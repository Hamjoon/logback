package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Token_hashCode_2_Test {

    // ---------------------------------------------------------------------
    private int expectedHash(Token.Type type, String payload) {
        int result = (type != null) ? type.hashCode() : 0;
        result = 31 * result + (payload != null ? payload.hashCode() : 0);
        return result;
    }

    /**
     * Supplies tokens for the generic hash‑code verification.
     */
    private static Stream<Arguments> hashCodeProvider() {
        return Stream.of(// Both fields null – expected 0
        Arguments.of(new Token(null, null), "Both type and payload are null – result should be 0"), // Null type, non‑null payload
        Arguments.of(new Token(null, "payload"), "Null type, non‑null payload – result should be payload.hashCode()"), // Non‑null type, null payload
        Arguments.of(new Token(Token.Type.CURLY_LEFT, null), "Non‑null type (CURLY_LEFT), null payload – result should be 31 * type.hashCode()"), // Both non‑null
        Arguments.of(new Token(Token.Type.DEFAULT, "data"), "Both type (DEFAULT) and payload (\"data\") non‑null – combined hash"), // START token with null payload
        Arguments.of(new Token(Token.Type.START, null), "START type with null payload – 31 * START.hashCode()"), // CURLY_RIGHT with empty string payload
        Arguments.of(new Token(Token.Type.CURLY_RIGHT, ""), "CURLY_RIGHT type with empty string payload – 31 * type.hashCode() + \"\".hashCode() (0)"), // Null type with empty string payload
        Arguments.of(new Token(null, ""), "Null type with empty string payload – should equal \"\".hashCode() (0)"), // Unicode payload
        Arguments.of(new Token(Token.Type.DEFAULT, "😀"), "DEFAULT type with Unicode payload – verifies Unicode handling"));
    }

    /**
     * Supplies pairs of tokens together with the expectation of equality.
     */
    private static Stream<Arguments> hashCodeEqualityProvider() {
        return Stream.of(// Static constant vs freshly created equivalent token
        Arguments.of(Token.START_TOKEN, new Token(Token.Type.START, null), true, "START_TOKEN constant should match a new Token(START, null)"), // Two distinct but equal tokens
        Arguments.of(new Token(Token.Type.CURLY_LEFT, "data"), new Token(Token.Type.CURLY_LEFT, "data"), true, "Two tokens with same type and payload must have identical hash codes"), // Tokens differing only in payload
        Arguments.of(new Token(Token.Type.CURLY_LEFT, "different"), new Token(Token.Type.CURLY_LEFT, "other"), false, "Tokens with different payloads should (in practice) yield different hash codes"));
    }

    @Test
    void hashCode_bothTypeAndPayloadNonNull() {
        // given
        // any enum constant
        Token.Type type = Token.Type.START;
        String payload = "somePayload";
        Token token = new Token(type, payload);
        // when
        int actual = token.hashCode();
        // then
        int expected = expectedHash(type, payload);
        assertEquals(expected, actual, "hashCode should combine type and payload hash codes correctly");
    }

    @Test
    void hashCode_typeNullPayloadNull() {
        // given
        Token token = new Token(null, null);
        // when
        int actual = token.hashCode();
        // then
        int expected = expectedHash(null, null);
        assertEquals(expected, actual, "hashCode should be 0 when both type and payload are null");
    }

    @Test
    void hashCode_typeNullPayloadNonNull() {
        // given
        String payload = "onlyPayload";
        Token token = new Token(null, payload);
        // when
        int actual = token.hashCode();
        // then
        int expected = expectedHash(null, payload);
        assertEquals(expected, actual, "hashCode should use only payload hash when type is null");
    }

    @Test
    void hashCode_typeNonNullPayloadNull() {
        // given
        // any enum constant
        Token.Type type = Token.Type.CURLY_LEFT;
        Token token = new Token(type, null);
        // when
        int actual = token.hashCode();
        // then
        int expected = expectedHash(type, null);
        assertEquals(expected, actual, "hashCode should use only type hash when payload is null");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("hashCodeProvider")
    void hashCode_computed(Token token, String description) {
        // Compute the expected value using the same algorithm as the implementation
        int expected = expectedHash(token.type, token.payload);
        assertEquals(expected, token.hashCode(), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("hashCodeEqualityProvider")
    void hashCode_equality(Token token, Token other, boolean shouldBeEqual, String description) {
        if (shouldBeEqual) {
            assertEquals(other.hashCode(), token.hashCode(), "Expected equal hash codes – " + description);
        } else {
            assertNotEquals(other.hashCode(), token.hashCode(), "Expected different hash codes – " + description);
        }
    }
}
