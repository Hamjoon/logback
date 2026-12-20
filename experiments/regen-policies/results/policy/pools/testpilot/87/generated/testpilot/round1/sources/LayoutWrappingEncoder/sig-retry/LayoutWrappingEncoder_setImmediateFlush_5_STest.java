package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link LayoutWrappingEncoder#setImmediateFlush(boolean)}.
 * The original test used a non‑existent {@code isImmediateFlush()} method.
 * This version reads the {@code immediateFlush} field via reflection,
 * which works regardless of the exact accessor name in the library version.
 */
public class LayoutWrappingEncoder_setImmediateFlush_5_STest {

    /**
     * Retrieves the current value of the {@code immediateFlush} field from the encoder.
     *
     * @param encoder the encoder instance
     * @return the current value of the immediateFlush flag
     * @throws ReflectiveOperationException if the field cannot be accessed
     */
    private static boolean getImmediateFlush(LayoutWrappingEncoder<?> encoder) throws ReflectiveOperationException {
        // The field is declared in EncoderBase, the superclass of LayoutWrappingEncoder.
        Field field = LayoutWrappingEncoder.class.getSuperclass().getDeclaredField("immediateFlush");
        field.setAccessible(true);
        return field.getBoolean(encoder);
    }

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Arrange: create a LayoutWrappingEncoder for String events.
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // The default value of immediateFlush should be true (as defined in EncoderBase).
        assertTrue("Default immediateFlush should be true", getImmediateFlush(encoder));

        // Act: set immediateFlush to false.
        encoder.setImmediateFlush(false);

        // Assert: the field reflects the new value.
        assertFalse("immediateFlush should be false after setting to false", getImmediateFlush(encoder));

        // Act again: set immediateFlush back to true.
        encoder.setImmediateFlush(true);

        // Assert: the field reflects true again.
        assertTrue("immediateFlush should be true after setting to true", getImmediateFlush(encoder));
    }
}
