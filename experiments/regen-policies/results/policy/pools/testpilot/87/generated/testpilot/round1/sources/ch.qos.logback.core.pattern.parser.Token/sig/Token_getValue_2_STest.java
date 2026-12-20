package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.parser.Token;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link Token#getValue()}.
 */
public class Token_getValue_2_STest {

    @Test
    public void testGetValue() throws Exception {
        // -----------------------------------------------------------------
        // 1. Token created with a non‑null value
        // -----------------------------------------------------------------
        Token tokenWithValue = createToken(1, "sampleValue");
        assertNotNull("Token should not be null", tokenWithValue);
        assertEquals("The value returned by getValue() must match the constructor argument",
                "sampleValue", tokenWithValue.getValue());

        // -----------------------------------------------------------------
        // 2. Token created with a null value
        // -----------------------------------------------------------------
        Token tokenWithNull = createToken(2, null);
        assertNotNull("Token should not be null even when value is null", tokenWithNull);
        assertNull("getValue() must return null when the token was constructed with null",
                tokenWithNull.getValue());
    }

    /**
     * Helper that creates a {@link Token} instance using reflection.
     * The {@code Token} class has two public constructors in different
     * Logback versions:
     * <ul>
     *   <li>Token(int type, String value)</li>
     *   <li>Token(int type, String value, int start, int end)</li>
     * </ul>
     * This method tries the simpler two‑argument constructor first and,
     * if it does not exist, falls back to the four‑argument one using
     * dummy start/end positions.
     */
    private Token createToken(int type, String value) throws Exception {
        try {
            Constructor<Token> ctor = Token.class.getDeclaredConstructor(int.class, String.class);
            return ctor.newInstance(type, value);
        } catch (NoSuchMethodException e) {
            // Fall back to the (int, String, int, int) constructor
            Constructor<Token> ctor = Token.class.getDeclaredConstructor(int.class, String.class, int.class, int.class);
            // Use 0 for start/end – they are irrelevant for the value test
            return ctor.newInstance(type, value, 0, 0);
        }
    }
}
