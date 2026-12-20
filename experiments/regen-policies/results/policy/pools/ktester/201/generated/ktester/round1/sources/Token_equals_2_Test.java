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
class Token_equals_2_Test {

    /**
     * Supplies arguments for {@link #equals_branchCoverage(String, Token, Object, boolean)}.
     *
     * Each {@link Arguments} entry corresponds to one JSON test case:
     * <ul>
     *   <li>Identity check – same instance.</li>
     *   <li>Null argument.</li>
     *   <li>Different runtime class.</li>
     *   <li>Same class but different {@code Type}.</li>
     *   <li>Same type, both payloads {@code null}.</li>
     *   <li>Same type, equal non‑null payloads.</li>
     *   <li>Same type, different payload strings.</li>
     *   <li>Same type, one payload {@code null} and the other non‑null.</li>
     * </ul>
     */
    private static Stream<Arguments> provideEqualsBranchCoverageCases() {
        // 1. Identity check – the argument is the same instance as the caller.
        Token identityToken = new Token(Token.Type.START, "payload");
        // 2. Null argument.
        Token nullToken = new Token(Token.Type.CURLY_LEFT, "payload");
        // 3. Different runtime class (plain Object).
        Token diffClassToken = new Token(Token.Type.CURLY_RIGHT, "payload");
        // 4. Same class but different Type enum.
        Token diffTypeToken = new Token(Token.Type.CURLY_LEFT, null);
        // 5. Same type and both payloads null.
        Token bothNullPayloadToken = new Token(Token.Type.START, null);
        // 6. Same type and equal non‑null payloads.
        Token samePayloadToken1 = new Token(Token.Type.DEFAULT, "sep");
        Token samePayloadToken2 = new Token(Token.Type.DEFAULT, "sep");
        // 7. Same type but payload strings differ.
        Token diffPayloadToken1 = new Token(Token.Type.DEFAULT, "sep");
        Token diffPayloadToken2 = new Token(Token.Type.DEFAULT, "different");
        // 8. Same type, one payload null and the other non‑null.
        Token oneNullPayloadToken = new Token(Token.Type.DEFAULT, null);
        Token otherNonNullPayloadToken = new Token(Token.Type.DEFAULT, "notNull");
        return Stream.of(// Identity
        Arguments.of("Identity check – the argument is the same instance as the caller, should return true.", identityToken, identityToken, true), // Null argument
        Arguments.of("Null argument – equals must return false when the other object is null.", nullToken, null, false), // Different class
        Arguments.of("Different runtime class – argument is an Object that is not a Token, should return false.", diffClassToken, new Object(), false), // Different Type
        Arguments.of("Same class but different Type enum – type fields differ, equals should return false.", diffTypeToken, new Token(Token.Type.CURLY_RIGHT, null), false), // Same type, both payloads null
        Arguments.of("Same type and both payloads are null – should be considered equal.", bothNullPayloadToken, new Token(Token.Type.START, null), true), // Same type, equal non‑null payloads
        Arguments.of("Same type and equal non‑null payloads – equals should return true.", samePayloadToken1, samePayloadToken2, true), // Same type, different payload strings
        Arguments.of("Same type but payload strings differ – should return false.", diffPayloadToken1, diffPayloadToken2, false), // Same type, one payload null and the other non‑null
        Arguments.of("Same type, one payload null and the other non‑null – should return false.", oneNullPayloadToken, otherNonNullPayloadToken, false));
    }

    @Test
    @DisplayName("equals should be true for the same instance (reflexive)")
    void equals_isReflexive() {
        Token token = new Token(Token.Type.START, "payload");
        assertTrue(token.equals(token), "Token must be equal to itself");
    }

    @Test
    @DisplayName("equals should return false when compared with null")
    void equals_nullComparison() {
        Token token = new Token(Token.Type.CURLY_LEFT, "payload");
        assertFalse(token.equals(null), "Token must not be equal to null");
    }

    @Test
    @DisplayName("equals should return false when compared with different class")
    void equals_differentClass() {
        Token token = new Token(Token.Type.CURLY_RIGHT, "payload");
        assertFalse(token.equals("some string"), "Token must not be equal to an object of another class");
    }

    @Test
    @DisplayName("equals should be true for two tokens with same type and same non‑null payload")
    void equals_sameTypeSamePayload() {
        Token t1 = new Token(Token.Type.DEFAULT, "same");
        Token t2 = new Token(Token.Type.DEFAULT, "same");
        assertTrue(t1.equals(t2), "Tokens with identical type and payload must be equal");
        assertTrue(t2.equals(t1), "Equality must be symmetric");
    }

    @Test
    @DisplayName("equals should be true for two tokens with same type and both payloads null")
    void equals_sameTypeBothPayloadsNull() {
        Token t1 = new Token(Token.Type.START, null);
        Token t2 = new Token(Token.Type.START, null);
        assertTrue(t1.equals(t2), "Tokens with identical type and null payloads must be equal");
    }

    @Test
    @DisplayName("equals should be false when types differ")
    void equals_differentType() {
        Token t1 = new Token(Token.Type.START, "payload");
        Token t2 = new Token(Token.Type.CURLY_LEFT, "payload");
        assertFalse(t1.equals(t2), "Tokens with different types must not be equal");
    }

    @Test
    @DisplayName("equals should be false when payloads differ (both non‑null)")
    void equals_differentPayload() {
        Token t1 = new Token(Token.Type.CURLY_RIGHT, "first");
        Token t2 = new Token(Token.Type.CURLY_RIGHT, "second");
        assertFalse(t1.equals(t2), "Tokens with same type but different payloads must not be equal");
    }

    @Test
    @DisplayName("equals should be false when one payload is null and the other is not")
    void equals_onePayloadNull() {
        Token t1 = new Token(Token.Type.DEFAULT, null);
        Token t2 = new Token(Token.Type.DEFAULT, "notNull");
        assertFalse(t1.equals(t2), "Tokens with one null payload and one non‑null payload must not be equal");
        assertFalse(t2.equals(t1), "Equality must be symmetric even when payload nullity differs");
    }

    /**
     * Parameterized test that exercises each branch of {@link Token#equals(Object)}.
     * The data set mirrors the JSON test cases provided in the task description.
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideEqualsBranchCoverageCases")
    void equals_branchCoverage(String description, Token tokenUnderTest, Object other, boolean expected) {
        assertEquals(expected, tokenUnderTest.equals(other), description);
    }
}
