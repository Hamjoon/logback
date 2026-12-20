package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#getType()}.
 *
 * The {@code TokenConverter} class stores its type in a (package‑private) field
 * named {@code type}.  The test creates an instance, injects a known value into
 * that field via reflection and then verifies that {@code getType()} returns the
 * injected value.
 */
public class TokenConverter_getType_3_SBTest {

    @Test
    public void testGetType() throws Exception {
        // Create a fresh instance using the public no‑arg constructor.
        TokenConverter tokenConverter = new TokenConverter();

        // Use reflection to set the internal 'type' field to a known value.
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);
        int expected = 12345;
        typeField.setInt(tokenConverter, expected);

        // Verify that getType() returns the value we injected.
        assertEquals("getType() should return the value stored in the 'type' field",
                     expected, tokenConverter.getType());
    }
}
