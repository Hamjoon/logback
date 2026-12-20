package ch.qos.logback.core.encoder;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class LayoutWrappingEncoder_setImmediateFlush_5_SDTest {

    @Test
    public void testSetImmediateFlush() throws Exception {
        // Create an encoder instance (generic type is irrelevant for this test)
        LayoutWrappingEncoder<String> encoder = new LayoutWrappingEncoder<>();

        // Access the private 'immediateFlush' field via reflection
        Field immediateFlushField = LayoutWrappingEncoder.class.getDeclaredField("immediateFlush");
        immediateFlushField.setAccessible(true);

        // Verify the default value is true
        assertTrue("Default immediateFlush should be true", (Boolean) immediateFlushField.get(encoder));

        // Set to false and verify
        encoder.setImmediateFlush(false);
        assertFalse("immediateFlush should be false after setting to false", (Boolean) immediateFlushField.get(encoder));

        // Set back to true and verify
        encoder.setImmediateFlush(true);
        assertTrue("immediateFlush should be true after setting to true", (Boolean) immediateFlushField.get(encoder));
    }
}
