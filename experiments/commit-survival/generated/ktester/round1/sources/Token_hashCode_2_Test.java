package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Token_hashCode_2_Test {

    /**
     * Helper method that mirrors the implementation of Token.hashCode()
     * to compute the expected value without invoking the method under test.
     */
    private int expectedHashCode(Token.Type type, String payload) {
        int result = (type != null) ? type.hashCode() : 0;
        result = 31 * result + (payload != null ? payload.hashCode() : 0);
        return result;
    }

    /**
     * Provides a stream of (type, payload) pairs that exercise the normal
     * computation path of {@link Token#hashCode()}. The expected value is
     * derived via {@link #expectedHashCode(Token.Type, String)}.
     */
    private static Stream<Arguments> hashCodeSimpleCases() {
        return Stream.of(// both null – already tested explicitly but kept for completeness
        Arguments.of(null, null), // only type non‑null
        Arguments.of(Token.Type.START, null), Arguments.of(Token.Type.CURLY_RIGHT, null), Arguments.of(Token.Type.DEFAULT, null), // only payload non‑null
        Arguments.of(null, "sample"), Arguments.of(null, ""), Arguments.of(null, "samplePayload"), // both non‑null – a representative subset
        Arguments.of(Token.Type.CURLY_LEFT, "payload"), Arguments.of(Token.Type.DEFAULT, ""), Arguments.of(Token.Type.START, "sample"), Arguments.of(Token.Type.START, "same"), Arguments.of(Token.Type.CURLY_RIGHT, "payload"));
    }

    @Test
    void hashCode_whenBothTypeAndPayloadAreNull_returnsZero() {
        // given
        Token token = new Token(null, null);
        // when
        int actual = token.hashCode();
        // then
        int expected = expectedHashCode(null, null);
        assertEquals(expected, actual, "hashCode should be 0 when both type and payload are null");
    }

    @Test
    void hashCode_whenOnlyTypeIsNonNull_returnsTypeHash() {
        // given
        // using a known enum constant
        Token.Type type = Token.Type.START;
        Token token = new Token(type, null);
        // when
        int actual = token.hashCode();
        // then
        int expected = expectedHashCode(type, null);
        assertEquals(expected, actual, "hashCode should incorporate only the type's hash when payload is null");
    }

    @Test
    void hashCode_whenOnlyPayloadIsNonNull_returnsPayloadHash() {
        // given
        String payload = "samplePayload";
        Token token = new Token(null, payload);
        // when
        int actual = token.hashCode();
        // then
        int expected = expectedHashCode(null, payload);
        assertEquals(expected, actual, "hashCode should incorporate only the payload's hash when type is null");
    }

    @Test
    void hashCode_whenBothTypeAndPayloadAreNonNull_returnsCombinedHash() {
        // given
        Token.Type type = Token.Type.CURLY_LEFT;
        String payload = "anotherPayload";
        Token token = new Token(type, payload);
        // when
        int actual = token.hashCode();
        // then
        int expected = expectedHashCode(type, payload);
        assertEquals(expected, actual, "hashCode should combine type and payload hashes according to the implementation");
    }

    @Test
    void hashCode_consistencyAcrossMultipleInvocations() {
        // given
        Token token = new Token(Token.Type.DEFAULT, "consistent");
        // when
        int first = token.hashCode();
        int second = token.hashCode();
        int third = token.hashCode();
        // then
        assertEquals(first, second, "hashCode should be consistent across calls");
        assertEquals(second, third, "hashCode should be consistent across calls");
    }

    @ParameterizedTest(name = "hashCode(type={0}, payload={1})")
    @MethodSource("hashCodeSimpleCases")
    void hashCode_parameterized(Token.Type type, String payload) {
        Token token = new Token(type, payload);
        int actual = token.hashCode();
        int expected = expectedHashCode(type, payload);
        assertEquals(expected, actual, () -> String.format("Unexpected hashCode for type=%s, payload=%s", type, payload));
    }

    @Test
    void hashCode_sameStateDifferentInstances() {
        Token t1 = new Token(Token.Type.DEFAULT, "same");
        Token t2 = new Token(Token.Type.DEFAULT, "same");
        assertEquals(t1.hashCode(), t2.hashCode(), "Tokens with identical state must have identical hashCode values");
    }

    @Test
    void hashCode_differentPayloadProducesDifferentHash() {
        Token t1 = new Token(Token.Type.DEFAULT, "same");
        Token t2 = new Token(Token.Type.DEFAULT, "different");
        assertNotEquals(t1.hashCode(), t2.hashCode(), "Changing only the payload must affect the hashCode");
    }

    @Test
    void hashCode_differentTypeProducesDifferentHash() {
        Token t1 = new Token(Token.Type.DEFAULT, "common");
        Token t2 = new Token(Token.Type.START, "common");
        assertNotEquals(t1.hashCode(), t2.hashCode(), "Changing only the type must affect the hashCode");
    }

    @Test
    void hashCode_emptyStringPayloadEqualsZeroWhenTypeIsNull() {
        Token token = new Token(null, "");
        int actual = token.hashCode();
        int expected = expectedHashCode(null, "");
        assertEquals(expected, actual, "Empty string payload with null type should yield payload.hashCode() (which is 0)");
    }

    @Test
    void hashCode_nonNullTypeWithEmptyStringPayload() {
        Token token = new Token(Token.Type.DEFAULT, "");
        int actual = token.hashCode();
        int expected = expectedHashCode(Token.Type.DEFAULT, "");
        assertEquals(expected, actual, "Empty string payload should still be accounted for in the combined formula");
    }

    @Test
    void hashCode_deterministicAcrossRepeatedCalls() {
        Token token = new Token(Token.Type.DEFAULT, "idempotent");
        int first = token.hashCode();
        int second = token.hashCode();
        assertEquals(first, second, "Repeated invocations must return the same hashCode value");
    }
}