package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link TokenConverter#setType(int)}.
 */
public class TokenConverter_setType_4_SBTest {

    @Test
    public void testSetType() throws Exception {
        // TokenConverter is abstract, so we create a minimal concrete instance.
        TokenConverter converter = new TokenConverter() {
            // No‑op implementations – the abstract methods are not relevant for this test.
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
        };

        // Verify that setType correctly writes the supplied value into the private 'type' field.
        int[] testValues = {0, 1, -5, Integer.MAX_VALUE};
        Field typeField = TokenConverter.class.getDeclaredField("type");
        typeField.setAccessible(true);

        for (int value : testValues) {
            converter.setType(value);
            int actual = (int) typeField.get(converter);
            assertEquals("The internal 'type' field should be set to the value passed to setType()", value, actual);
        }
    }
}
