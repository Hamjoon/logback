package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setImmediateFlush_5_SDTest {

    @Test
    public void testSetImmediateFlush() {
        // Create an instance of the encoder (generic type can be String for simplicity)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // By default the immediateFlush flag should be true (as defined in EncoderBase)
        assertTrue("Default immediateFlush should be true", encoder.isImmediateFlush());

        // Set the flag to false and verify the change is reflected
        encoder.setImmediateFlush(false);
        assertFalse("immediateFlush should be false after setting to false", encoder.isImmediateFlush());

        // Set the flag back to true and verify again
        encoder.setImmediateFlush(true);
        assertTrue("immediateFlush should be true after setting to true", encoder.isImmediateFlush());
    }
}
