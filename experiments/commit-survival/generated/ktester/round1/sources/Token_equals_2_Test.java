package ch.qos.logback.core.subst;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
/* Import the correct Token.Type enum (not Node.Type) */
import ch.qos.logback.core.subst.Token.Type;

@ExtendWith(MockitoExtension.class)
class Token_equals_2_Test {

    /**
     * Simple subclass used for the “Subclass Inequality” group.
     */
    private static final class TokenSubclass extends Token {

        TokenSubclass(Type type, String payload) {
            super(type, payload);
        }
    }

    /**
     * Factory method to keep the test code readable.
     */
    private static Token token(Type type, String payload) {
        return new Token(type, payload);
    }

    static Stream<Arguments> identityAndNullChecks() {
        Token token = token(Type.START, "payload");
        return Stream.of(// same instance -> true
        Arguments.of(token, token, true, "Calling equals on the same Token instance should return true (identity check)."), // null -> false
        Arguments.of(token, null, false, "Passing null should cause the method to return false (null check)."));
    }

    static Stream<Arguments> sameTypeAndSamePayload() {
        Token token1 = token(Type.START, "payload");
        Token token2 = new Token(Type.START, "payload");
        // predefined constant (type START, payload null)
        Token tokenConst = Token.START_TOKEN;
        return Stream.of(// distinct instances, same non‑null payload
        Arguments.of(token1, token2, true, "Two distinct Token instances with identical type (START) and identical non‑null payload should be equal."), // both are the predefined constant (null payload)
        Arguments.of(tokenConst, Token.START_TOKEN, true, "Both tokens are the predefined START_TOKEN constant; they have the same type and a null payload, so equals should return true."));
    }

    static Stream<Arguments> sameTypeDifferentPayload() {
        Token subject = token(Type.CURLY_LEFT, "payload1");
        return Stream.of(// same type, different non‑null payloads
        Arguments.of(subject, new Token(Type.CURLY_LEFT, "payload2"), false, "Tokens share the same type (CURLY_LEFT) but have different payload strings; equals must return false."), // same type, one payload null, the other non‑null
        Arguments.of(subject, new Token(Type.CURLY_RIGHT, null), false, "One token has a null payload, the other (the test subject) has a non‑null payload; same type (CURLY_RIGHT) but payload mismatch leads to false."));
    }

    static Stream<Arguments> payloadNullityVariations() {
        Token subject = token(Type.DEFAULT, null);
        return Stream.of(// both payloads null
        Arguments.of(subject, new Token(Type.DEFAULT, null), true, "Both tokens have type DEFAULT and both payloads are null; equals should treat null payloads as equal."), // subject null payload, other non‑null payload
        Arguments.of(subject, new Token(Type.DEFAULT, "nonNull"), false, "Subject token has null payload, other token has a non‑null payload; despite same type, equals must return false."));
    }

    static Stream<Arguments> differentTypeInequality() {
        Token subject = token(Type.DEFAULT, null);
        return Stream.of(// different type, both payload null
        Arguments.of(subject, new Token(Type.START, null), false, "Tokens have different types (subject is DEFAULT, other is START) and both payloads are null; equals must return false."), // different type, both payload non‑null
        Arguments.of(subject, new Token(Type.CURLY_LEFT, "payload"), false, "Different types (DEFAULT vs CURLY_LEFT) with non‑null payloads; equality should be false."));
    }

    static Stream<Arguments> crossClassInequality() {
        Token subject = token(Type.DEFAULT, "payload");
        return Stream.of(Arguments.of(subject, "some string", false, "Comparing a Token with an instance of an unrelated class (String) must return false."), Arguments.of(subject, new Object(), false, "Comparing a Token with a plain Object should also return false."));
    }

    static Stream<Arguments> subclassInequality() {
        Token subject = token(Type.DEFAULT, null);
        TokenSubclass subclassInstance = new TokenSubclass(Type.DEFAULT, null);
        return Stream.of(Arguments.of(subject, subclassInstance, false, "Even though TokenSubclass extends Token and has identical state, getClass() differs, so equals must return false."));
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
        Object other = new Object();
        assertFalse(token.equals(other), "Token should not be equal to an object of another class");
    }

    @Test
    void equals_sameTypeAndPayload_returnsTrue() {
        Token token1 = new Token(Token.Type.DEFAULT, "samePayload");
        Token token2 = new Token(Token.Type.DEFAULT, "samePayload");
        assertTrue(token1.equals(token2), "Tokens with same type and payload should be equal");
        assertTrue(token2.equals(token1), "Equality should be symmetric");
    }

    @Test
    void equals_sameTypeDifferentPayload_returnsFalse() {
        Token token1 = new Token(Token.Type.START, "payload1");
        Token token2 = new Token(Token.Type.START, "payload2");
        assertFalse(token1.equals(token2), "Tokens with same type but different payload should not be equal");
    }

    @Test
    void equals_differentTypeSamePayload_returnsFalse() {
        Token token1 = new Token(Token.Type.CURLY_LEFT, "payload");
        Token token2 = new Token(Token.Type.CURLY_RIGHT, "payload");
        assertFalse(token1.equals(token2), "Tokens with different type but same payload should not be equal");
    }

    @Test
    void equals_bothPayloadNullSameType_returnsTrue() {
        Token token1 = new Token(Token.Type.DEFAULT, null);
        Token token2 = new Token(Token.Type.DEFAULT, null);
        assertTrue(token1.equals(token2), "Tokens with same type and both payloads null should be equal");
    }

    @Test
    void equals_onePayloadNullOtherNotNull_returnsFalse() {
        Token token1 = new Token(Token.Type.DEFAULT, null);
        Token token2 = new Token(Token.Type.DEFAULT, "notNull");
        assertFalse(token1.equals(token2), "Token with null payload should not equal token with non‑null payload");
        assertFalse(token2.equals(token1), "Symmetric check for null vs non‑null payload");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("identityAndNullChecks")
    @DisplayName("Identity and Null Checks")
    void equals_identityAndNullChecks(Token subject, Object other, boolean expected, String description) {
        assertEquals(expected, subject.equals(other), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("sameTypeAndSamePayload")
    @DisplayName("Same Type and Same Payload")
    void equals_sameTypeAndSamePayload(Token subject, Object other, boolean expected, String description) {
        assertEquals(expected, subject.equals(other), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("sameTypeDifferentPayload")
    @DisplayName("Same Type, Different Payload")
    void equals_sameTypeDifferentPayload(Token subject, Object other, boolean expected, String description) {
        assertEquals(expected, subject.equals(other), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("payloadNullityVariations")
    @DisplayName("Payload Nullity Variations")
    void equals_payloadNullityVariations(Token subject, Object other, boolean expected, String description) {
        assertEquals(expected, subject.equals(other), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("differentTypeInequality")
    @DisplayName("Different Type Inequality")
    void equals_differentTypeInequality(Token subject, Object other, boolean expected, String description) {
        assertEquals(expected, subject.equals(other), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("crossClassInequality")
    @DisplayName("Cross‑Class Inequality")
    void equals_crossClassInequality(Token subject, Object other, boolean expected, String description) {
        assertEquals(expected, subject.equals(other), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("subclassInequality")
    @DisplayName("Subclass Inequality")
    void equals_subclassInequality(Token subject, Object other, boolean expected, String description) {
        assertEquals(expected, subject.equals(other), description);
    }
}
