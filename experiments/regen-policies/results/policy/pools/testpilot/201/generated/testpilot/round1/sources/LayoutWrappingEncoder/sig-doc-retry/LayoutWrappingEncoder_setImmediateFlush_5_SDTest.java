package ch.qos.logback.core.encoder;

import org.junit.Test;
import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setImmediateFlush_5_SDTest {

    @Test
    public void testSetImmediateFlush() {
        // Create an encoder instance (generic type is irrelevant for this test)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Verify the default value is true using the public API
        assertTrue("Default immediateFlush should be true", encoder.isImmediateFlush());

        // Set to false and verify via the public getter
        encoder.setImmediateFlush(false);
        assertFalse("immediateFlush should be false after setting to false", encoder.isImmediateFlush());

        // Set back to true and verify via the public getter
        encoder.setImmediateFlush(true);
        assertTrue("immediateFlush should be true after setting to true", encoder.isImmediateFlush());
    }
}
