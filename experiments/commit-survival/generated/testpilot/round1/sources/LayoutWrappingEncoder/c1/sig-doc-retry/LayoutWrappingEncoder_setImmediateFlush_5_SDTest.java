package ch.qos.logback.core.encoder;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setImmediateFlush_5_SDTest {

    /**
     * Retrieves the value of the private {@code immediateFlush} field from the given encoder
     * using reflection. This is necessary because the version of {@code LayoutWrappingEncoder}
     * available in the test environment does not expose a public {@code isImmediateFlush()}
     * accessor.
     */
    private static boolean getImmediateFlush(LayoutWrappingEncoder<?> encoder) {
        try {
            Field f = EncoderBase.class.getDeclaredField("immediateFlush");
            f.setAccessible(true);
            return (Boolean) f.get(encoder);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access immediateFlush field", e);
        }
    }

    @Test
    public void testSetImmediateFlush() {
        // Create an instance of the encoder (generic type can be String for simplicity)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // By default the immediateFlush flag should be true (as defined in EncoderBase)
        assertTrue("Default immediateFlush should be true", getImmediateFlush(encoder));

        // Set the flag to false and verify the change is reflected
        encoder.setImmediateFlush(false);
        assertFalse("immediateFlush should be false after setting to false", getImmediateFlush(encoder));

        // Set the flag back to true and verify again
        encoder.setImmediateFlush(true);
        assertTrue("immediateFlush should be true after setting to true", getImmediateFlush(encoder));
    }
}
