package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link LayoutWrappingEncoder#setImmediateFlush(boolean)}.
 *
 * The original test used {@code encoder.isImmediateFlush()}, but the
 * {@code isImmediateFlush()} method is not present in the version of
 * {@code LayoutWrappingEncoder} available on the class‑path.  To keep the test
 * independent of the exact Logback version we read the {@code immediateFlush}
 * field via reflection.
 */
public class LayoutWrappingEncoder_setImmediateFlush_5_STest {

    /**
     * Retrieves the current value of the {@code immediateFlush} flag from the
     * given encoder using reflection.
     *
     * @param encoder the encoder whose flag should be read
     * @return the current value of {@code immediateFlush}
     */
    private static boolean getImmediateFlush(LayoutWrappingEncoder<?> encoder) {
        try {
            // The field is declared in EncoderBase, the superclass of LayoutWrappingEncoder
            Field field = EncoderBase.class.getDeclaredField("immediateFlush");
            field.setAccessible(true);
            return (Boolean) field.get(encoder);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access immediateFlush field", e);
        }
    }

    @Test
    public void testSetImmediateFlush() {
        // Arrange: create a LayoutWrappingEncoder with a mocked Layout
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);

        // The default value defined in EncoderBase is true
        assertTrue("Immediate flush should be true by default", getImmediateFlush(encoder));

        // Act: disable immediate flush
        encoder.setImmediateFlush(false);

        // Assert: the flag is now false
        assertFalse("Immediate flush should be false after disabling", getImmediateFlush(encoder));

        // Act: re‑enable immediate flush
        encoder.setImmediateFlush(true);

        // Assert: the flag is true again
        assertTrue("Immediate flush should be true after re‑enabling", getImmediateFlush(encoder));
    }
}
