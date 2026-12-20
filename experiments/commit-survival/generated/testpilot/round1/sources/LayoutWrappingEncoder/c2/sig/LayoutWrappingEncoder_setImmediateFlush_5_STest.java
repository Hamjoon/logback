package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link LayoutWrappingEncoder#setImmediateFlush(boolean)}.
 */
public class LayoutWrappingEncoder_setImmediateFlush_5_STest {

    @Test
    public void testSetImmediateFlush() {
        // Arrange: create encoder and a mock layout
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = (Layout<String>) Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);
        encoder.start();

        // Act & Assert: default value should be true
        assertTrue("Immediate flush should be true after start", encoder.isImmediateFlush());

        // Change to false and verify
        encoder.setImmediateFlush(false);
        assertFalse("Immediate flush should be false after setImmediateFlush(false)", encoder.isImmediateFlush());

        // Change back to true and verify
        encoder.setImmediateFlush(true);
        assertTrue("Immediate flush should be true after setImmediateFlush(true)", encoder.isImmediateFlush());

        // Clean up
        encoder.stop();
    }
}
