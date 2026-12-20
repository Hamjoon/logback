package ch.qos.logback.core.pattern.parser;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Token_equals_Test {

    @Test
    void equalsSameReference_returnsTrue() {
        Token token = new Token(42, "answer");
        assertTrue(token.equals(token), "Token should be equal to itself");
    }

    @Test
    void equalsDifferentClass_returnsFalse() {
        Token token = new Token(1, "value");
        assertFalse(token.equals("not a token"), "Token should not be equal to an object of a different class");
    }

    @Test
    void equalsDifferentType_returnsFalse() {
        Token token1 = new Token(1, "value");
        Token token2 = new Token(2, "value");
        assertFalse(token1.equals(token2), "Tokens with different type should not be equal");
    }

    @Test
    void equalsDifferentValue_returnsFalse() {
        Token token1 = new Token(1, "value1");
        Token token2 = new Token(1, "value2");
        assertFalse(token1.equals(token2), "Tokens with same type but different value should not be equal");
    }

    @Test
    void equalsBothValuesNull_returnsTrue() {
        Token token1 = new Token(1);
        Token token2 = new Token(1);
        assertTrue(token1.equals(token2), "Tokens with same type and both null values should be equal");
    }

    @Test
    void equalsOneValueNullOtherNot_returnsFalse() {
        Token tokenWithNull = new Token(1);
        Token tokenWithValue = new Token(1, "nonNull");
        assertFalse(tokenWithNull.equals(tokenWithValue), "Token with null value should not equal token with non‑null value");
        assertFalse(tokenWithValue.equals(tokenWithNull), "Symmetric check: non‑null vs null value");
    }

    @Test
    void equalsIgnoresOptionsList() {
        List<String> opts = List.of("opt1", "opt2");
        // Assuming a constructor that accepts an options list exists.
        Token tokenWithOpts = new Token(1, "value", opts);
        Token tokenWithoutOpts = new Token(1, "value");
        assertTrue(tokenWithOpts.equals(tokenWithoutOpts), "Equality should be based only on type and value, optionsList must be ignored");
    }
}
