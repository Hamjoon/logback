package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link LayoutWrappingEncoder#setImmediateFlush(boolean)}.
 * The original test used {@code isImmediateFlush()}, which is not present in the
 * version of Logback used for this kata. The correct accessor is {@code getImmediateFlush()}.
 */
public class LayoutWrappingEncoder_setImmediateFlush_5_STest {

    @Test
    public void testSetImmediateFlush() {
        // Create encoder instance for a concrete type (String)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Provide a mock Layout to satisfy internal requirements (no NPE on setLayout)
        Layout<String> mockLayout = Mockito.mock(Layout.class);
        encoder.setLayout(mockLayout);

        // Verify the default value (as defined in EncoderBase) is true
        assertTrue("Immediate flush should be true by default", encoder.getImmediateFlush());

        // Change to false and verify
        encoder.setImmediateFlush(false);
        assertFalse("Immediate flush should be false after setting to false", encoder.getImmediateFlush());

        // Change back to true and verify again
        encoder.setImmediateFlush(true);
        assertTrue("Immediate flush should be true after setting to true", encoder.getImmediateFlush());
    }
}
