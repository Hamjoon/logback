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
        // Arrange: create a LayoutWrappingEncoder with a mocked Layout
        @SuppressWarnings("unchecked")
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();
        encoder.setLayout(mockLayout);

        // The default value defined in EncoderBase is true
        assertTrue("Immediate flush should be true by default", encoder.isImmediateFlush());

        // Act: disable immediate flush
        encoder.setImmediateFlush(false);

        // Assert: the flag is now false
        assertFalse("Immediate flush should be false after disabling", encoder.isImmediateFlush());

        // Act: re‑enable immediate flush
        encoder.setImmediateFlush(true);

        // Assert: the flag is true again
        assertTrue("Immediate flush should be true after re‑enabling", encoder.isImmediateFlush());
    }
}
