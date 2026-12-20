package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link LayoutWrappingEncoder#setImmediateFlush(boolean)}.
 */
public class LayoutWrappingEncoder_setImmediateFlush_5_STest {

    /**
     * Helper that reads the {@code immediateFlush} field from {@link EncoderBase}
     * via reflection. This is used because the version of Logback under test does
     * not expose a public {@code isImmediateFlush()} accessor.
     */
    private static boolean getImmediateFlushViaReflection(LayoutWrappingEncoder<?> encoder) {
        try {
            Field field = EncoderBase.class.getDeclaredField("immediateFlush");
            field.setAccessible(true);
            return (Boolean) field.get(encoder);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access immediateFlush field", e);
        }
    }

    @Test
    public void testSetImmediateFlush() {
        // Arrange: create encoder and a mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);
        encoder.start();

        // Act & Assert: default value should be true
        assertTrue("Immediate flush should be true after start",
                getImmediateFlushViaReflection(encoder));

        // Change to false and verify
        encoder.setImmediateFlush(false);
        assertFalse("Immediate flush should be false after setImmediateFlush(false)",
                getImmediateFlushViaReflection(encoder));

        // Change back to true and verify
        encoder.setImmediateFlush(true);
        assertTrue("Immediate flush should be true after setImmediateFlush(true)",
                getImmediateFlushViaReflection(encoder));

        // Clean up
        encoder.stop();
    }
}
