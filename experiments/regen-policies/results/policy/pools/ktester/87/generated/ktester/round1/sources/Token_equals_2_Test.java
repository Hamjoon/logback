package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class Token_equals_2_Test {

    private static Stream<Arguments> nullTypeAndPayloadProvider() {
        return Stream.of(// both null type, both null payload -> true
        Arguments.of(new Token(null, null), new Token(null, null), true, "Both tokens have null type and null payload"), // both null type, same non‑null payload -> true
        Arguments.of(new Token(null, "payload"), new Token(null, "payload"), true, "Both tokens have null type and identical non‑null payload"), // one null type, other non‑null type (DEFAULT), both payload null -> false
        Arguments.of(new Token(null, null), new Token(Token.Type.DEFAULT, null), false, "One token has null type, the other has non‑null type"), // Mixed null type/payload vs non‑null type/payload -> false
        Arguments.of(new Token(Token.Type.DEFAULT, null), new Token(null, null), false, "Token with non‑null type & null payload vs token with null type & null payload"), Arguments.of(new Token(Token.Type.DEFAULT, null), new Token(null, "payload"), false, "Token with non‑null type & null payload vs token with null type & non‑null payload"));
    }

    @Test
    void equals_sameInstance_returnsTrue() {
        Token token = new Token(Token.Type.START, "payload");
        assertTrue(token.equals(token), "Token should be equal to itself");
    }

    @Test
    void equals_null_returnsFalse() {
        Token token = new Token(Token.Type.CURLY_LEFT, "payload");
        assertFalse(token.equals(null), "Token should not be equal to null");
    }

    @Test
    void equals_differentClass_returnsFalse() {
        Token token = new Token(Token.Type.CURLY_RIGHT, "payload");
        String other = "I am not a Token";
        assertFalse(token.equals(other), "Token should not be equal to an object of another class");
    }

    @Test
    void equals_differentType_returnsFalse() {
        Token tokenA = new Token(Token.Type.START, "payload");
        Token tokenB = new Token(Token.Type.CURLY_LEFT, "payload");
        assertFalse(tokenA.equals(tokenB), "Tokens with different types should not be equal");
    }

    @Test
    void equals_sameTypeDifferentPayload_returnsFalse() {
        Token tokenA = new Token(Token.Type.DEFAULT, "payloadA");
        Token tokenB = new Token(Token.Type.DEFAULT, "payloadB");
        assertFalse(tokenA.equals(tokenB), "Tokens with same type but different payloads should not be equal");
    }

    @Test
    void equals_sameTypeBothPayloadNull_returnsTrue() {
        Token tokenA = new Token(Token.Type.START, null);
        Token tokenB = new Token(Token.Type.START, null);
        assertTrue(tokenA.equals(tokenB), "Tokens with same type and both payloads null should be equal");
    }

    @Test
    void equals_sameTypeOnePayloadNull_returnsFalse() {
        Token tokenA = new Token(Token.Type.CURLY_LEFT, null);
        Token tokenB = new Token(Token.Type.CURLY_LEFT, "notNull");
        assertFalse(tokenA.equals(tokenB), "Tokens where only one payload is null should not be equal");
    }

    @Test
    void equals_identicalFields_returnsTrue() {
        Token tokenA = new Token(Token.Type.CURLY_RIGHT, "samePayload");
        Token tokenB = new Token(Token.Type.CURLY_RIGHT, "samePayload");
        assertTrue(tokenA.equals(tokenB), "Tokens with identical type and payload should be equal");
    }

    @Test
    void equals_usingPredefinedStaticTokens() {
        // The static tokens have a null payload, they are equal only when the type matches.
        Token start1 = Token.START_TOKEN;
        Token start2 = new Token(Token.Type.START, null);
        Token curlyLeft = Token.CURLY_LEFT_TOKEN;
        assertTrue(start1.equals(start2), "START_TOKEN should be equal to another START token with null payload");
        assertFalse(start1.equals(curlyLeft), "START_TOKEN should not be equal to CURLY_LEFT_TOKEN");
    }

    @Test
    void equals_anonymousSubclass_returnsFalse() {
        // Anonymous subclass of Token – getClass() will differ.
        Token base = new Token(Token.Type.DEFAULT, "payload");
        Token sub = new Token(Token.Type.DEFAULT, "payload") {
        };
        assertFalse(base.equals(sub), "Token should not be equal to an anonymous subclass even if fields match");
        assertFalse(sub.equals(base), "Subclass instance should also reject equality with base Token");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullTypeAndPayloadProvider")
    void equals_nullTypeHandling(Token tokenA, Token tokenB, boolean expected, String description) {
        if (expected) {
            assertTrue(tokenA.equals(tokenB), description);
            assertTrue(tokenB.equals(tokenA), "Symmetric check: " + description);
        } else {
            assertFalse(tokenA.equals(tokenB), description);
            assertFalse(tokenB.equals(tokenA), "Symmetric check: " + description);
        }
    }

    @Test
    void equals_distinctStringInstancesWithSameContent_returnsTrue() {
        // Two distinct String objects with identical content should be considered equal.
        String payload1 = new String("same");
        String payload2 = new String("same");
        Token tokenA = new Token(Token.Type.CURLY_RIGHT, payload1);
        Token tokenB = new Token(Token.Type.CURLY_RIGHT, payload2);
        assertTrue(tokenA.equals(tokenB), "Tokens with identical content but distinct String instances should be equal");
    }

    @Test
    void equals_payloadNullVsNonNull_returnsFalse() {
        // One payload null, the other non‑null – should be false.
        Token tokenA = new Token(Token.Type.DEFAULT, null);
        Token tokenB = new Token(Token.Type.DEFAULT, "payload");
        assertFalse(tokenA.equals(tokenB), "Token with null payload should not equal token with non‑null payload");
    }

    @Test
    void equals_sameTypeSameNonNullPayload_returnsTrue() {
        Token tokenA = new Token(Token.Type.CURLY_RIGHT, "same");
        Token tokenB = new Token(Token.Type.CURLY_RIGHT, "same");
        assertTrue(tokenA.equals(tokenB), "Tokens with same type and identical non‑null payload should be equal");
    }

    @Test
    void equals_sameTypeDifferentNonNullPayload_returnsFalse() {
        Token tokenA = new Token(Token.Type.CURLY_RIGHT, "different");
        Token tokenB = new Token(Token.Type.CURLY_RIGHT, "other");
        assertFalse(tokenA.equals(tokenB), "Tokens with same type but different payload strings should not be equal");
    }
}