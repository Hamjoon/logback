package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link TokenConverter#getType()} method.
 * The test works with any concrete implementation of {@code TokenConverter}
 * by trying to use the (int, String) constructor if it exists, otherwise
 * falling back to a no‑arg constructor and setting the private {@code type}
 * field via reflection.
 */
public class TokenConverter_getType_3_SBTest {

    @Test
    public void testGetType() throws Exception {
        final int expected = 7;               // arbitrary test value
        TokenConverter converter;

        // Try to instantiate using a (int, String) constructor – this is the
        // constructor used by Logback's TokenConverter implementation.
        try {
            Constructor<TokenConverter> ctor =
                    TokenConverter.class.getDeclaredConstructor(int.class, String.class);
            ctor.setAccessible(true);
            converter = ctor.newInstance(expected, "dummyToken");
        } catch (NoSuchMethodException nsme) {
            // If such a constructor does not exist, fall back to a no‑arg
            // constructor and set the private 'type' field directly.
            Constructor<TokenConverter> ctor =
                    TokenConverter.class.getDeclaredConstructor();
            ctor.setAccessible(true);
            converter = ctor.newInstance();

            Field typeField = TokenConverter.class.getDeclaredField("type");
            typeField.setAccessible(true);
            typeField.setInt(converter, expected);
        }

        // Verify that getType returns the value we supplied / set.
        assertEquals("TokenConverter#getType() should return the value stored in the 'type' field",
                     expected, converter.getType());
    }
}
