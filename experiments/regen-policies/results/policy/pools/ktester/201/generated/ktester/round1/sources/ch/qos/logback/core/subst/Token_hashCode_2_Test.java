package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Token_hashCode_2_Test {

    // Tokens used in the tests
    private Token tokenBothNull;

    private Token tokenOnlyType;

    private Token tokenOnlyPayload;

    private Token tokenBothNonNull;

    @BeforeEach
    void setupBeforeEach() {
        // type = null, payload = null
        tokenBothNull = new Token(null, null);
        // type = START, payload = null
        tokenOnlyType = new Token(Token.Type.START, null);
        // type = null, payload = "payload"
        tokenOnlyPayload = new Token(null, "payload");
        // type = START, payload = "payload"
        tokenBothNonNull = new Token(Token.Type.START, "payload");
    }

    /**
     * Provides a stream of arguments: type, payload, and the expected hash code
     * computed using the same algorithm as {@link Token#hashCode()}.
     */
    private static Stream<Arguments> hashCodeProvider() {
        return Stream.of(// both null
        Arguments.of(null, null, 0), // only type
        Arguments.of(Token.Type.START, null, (31 * Token.Type.START.hashCode()) + 0), Arguments.of(Token.Type.CURLY_LEFT, null, (31 * Token.Type.CURLY_LEFT.hashCode()) + 0), // only payload
        Arguments.of(null, "a", (31 * 0) + "a".hashCode()), Arguments.of(null, "", (31 * 0) + "".hashCode()), // both non‑null
        Arguments.of(Token.Type.START, "payload", (31 * Token.Type.START.hashCode()) + "payload".hashCode()), Arguments.of(Token.Type.CURLY_RIGHT, "xyz", (31 * Token.Type.CURLY_RIGHT.hashCode()) + "xyz".hashCode()));
    }

    @Test
    void hashCode_whenBothTypeAndPayloadAreNull_returnsZero() {
        // (type == null ? 0 : type.hashCode()) -> 0, payload null adds 0
        int expected = 0;
        assertEquals(expected, tokenBothNull.hashCode(), "hashCode should be 0 when both type and payload are null");
    }

    @Test
    void hashCode_whenOnlyTypeIsNonNull_returnsTypeHashCode() {
        int typeHash = Token.Type.START.hashCode();
        // payload null contributes 0
        int expected = (31 * typeHash) + 0;
        assertEquals(expected, tokenOnlyType.hashCode(), "hashCode should incorporate only the type hash when payload is null");
    }

    @Test
    void hashCode_whenOnlyPayloadIsNonNull_returnsPayloadHashCode() {
        int payloadHash = "payload".hashCode();
        // type null contributes 0
        int expected = (31 * 0) + payloadHash;
        assertEquals(expected, tokenOnlyPayload.hashCode(), "hashCode should incorporate only the payload hash when type is null");
    }

    @Test
    void hashCode_whenBothTypeAndPayloadAreNonNull_returnsCombinedHashCode() {
        int typeHash = Token.Type.START.hashCode();
        int payloadHash = "payload".hashCode();
        int expected = (31 * typeHash) + payloadHash;
        assertEquals(expected, tokenBothNonNull.hashCode(), "hashCode should combine type and payload hash codes correctly");
    }

    /**
     * Parameterized test that verifies the hash code formula for a matrix of
     * possible {@code type} / {@code payload} combinations.
     */
    @ParameterizedTest(name = "[{index}] type={0}, payload={1}")
    @MethodSource("hashCodeProvider")
    void hashCode_formulaMatchesSpecification(Token.Type type, String payload, int expected) {
        Token token = new Token(type, payload);
        assertEquals(expected, token.hashCode(), () -> String.format("Unexpected hashCode for type=%s, payload=%s", type, payload));
    }

    /**
     * Verifies the hashCode/equals contract: two equal tokens must have the same hash code.
     */
    @Test
    void hashCode_andEqualsContract_equalTokensHaveSameHashCode() {
        Token t1 = new Token(Token.Type.DEFAULT, "same");
        Token t2 = new Token(Token.Type.DEFAULT, "same");
        assertEquals(t1, t2, "Tokens with identical type and payload should be equal");
        assertEquals(t1.hashCode(), t2.hashCode(), "Equal tokens must return identical hash codes");
    }

    /**
     * Verifies that tokens which are not equal (different type or payload) are
     * *likely* to have different hash codes. This is not a strict requirement,
     * but helps catch accidental hash collisions in the implementation.
     */
    @Test
    void hashCode_differentTokensUsuallyProduceDifferentHashCodes() {
        Token t1 = new Token(Token.Type.START, "payload");
        Token t2 = new Token(Token.Type.CURLY_LEFT, "payload");
        Token t3 = new Token(Token.Type.START, "different");
        // The contract does not demand different hash codes, but the current
        // implementation should produce different values.
        assertNotEquals(t1.hashCode(), t2.hashCode(), "Different types should yield different hash codes");
        assertNotEquals(t1.hashCode(), t3.hashCode(), "Different payloads should yield different hash codes");
    }
}