package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LayoutWrappingEncoder_setImmediateFlush_5_STest {

    @Test
    public void testSetImmediateFlush() {
        // Create encoder instance for a concrete type (String)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Provide a mock Layout to satisfy internal requirements (no NPE on setLayout)
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Verify the default value (as defined in EncoderBase) is true
        assertTrue("Immediate flush should be true by default", encoder.isImmediateFlush());

        // Change to false and verify
        encoder.setImmediateFlush(false);
        assertFalse("Immediate flush should be false after setting to false", encoder.isImmediateFlush());

        // Change back to true and verify again
        encoder.setImmediateFlush(true);
        assertTrue("Immediate flush should be true after setting to true", encoder.isImmediateFlush());
    }
}
