package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class FileAppender_setPrudent_11_STest {

    /**
     * Helper that reads the {@code bufferedIO} field from {@link OutputStreamAppender}
     * via reflection. The field is package‑private in some Logback versions, so we
     * cannot rely on a public accessor.
     */
    private static boolean getBufferedIO(FileAppender<?> appender) {
        try {
            // The field is declared in the superclass (OutputStreamAppender)
            Field f = appender.getClass().getSuperclass().getDeclaredField("bufferedIO");
            f.setAccessible(true);
            return (Boolean) f.get(appender);
        } catch (Exception e) {
            throw new AssertionError("Unable to access bufferedIO field via reflection", e);
        }
    }

    @Test
    public void testSetPrudent() {
        // Create a FileAppender instance (generic type is not relevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Verify the default state before invoking setPrudent
        assertFalse("Prudent mode should be disabled by default", appender.isPrudent());

        // Capture the default values of the related flags
        boolean defaultAppend = appender.isAppend();
        boolean defaultBufferedIO = getBufferedIO(appender);
        boolean defaultImmediateFlush = appender.isImmediateFlush();

        // Enable prudent mode
        appender.setPrudent(true);

        // Assert that prudent mode is now enabled
        assertTrue("Prudent mode should be enabled after setPrudent(true)", appender.isPrudent());

        // According to Logback's implementation, enabling prudent mode forces:
        // - append = true
        // - bufferedIO = false
        // - immediateFlush = true
        assertTrue("Append should be forced to true in prudent mode", appender.isAppend());
        assertFalse("BufferedIO should be forced to false in prudent mode", getBufferedIO(appender));
        assertTrue("ImmediateFlush should be forced to true in prudent mode", appender.isImmediateFlush());

        // Disable prudent mode again and verify that the flag is cleared,
        // while the other flags retain the values they had after prudent mode was set.
        appender.setPrudent(false);
        assertFalse("Prudent mode should be disabled after setPrudent(false)", appender.isPrudent());

        // The other flags are *not* automatically reverted by Logback,
        // so they should stay as they were after prudent mode was enabled.
        assertTrue("Append flag should remain true after disabling prudent mode", appender.isAppend());
        assertFalse("BufferedIO flag should remain false after disabling prudent mode", getBufferedIO(appender));
        assertTrue("ImmediateFlush flag should remain true after disabling prudent mode", appender.isImmediateFlush());

        // Finally, ensure that the default values we captured earlier differ from the
        // values forced by prudent mode (sanity check for the test itself).
        assertNotEquals("Default append flag should differ from prudent mode forced value",
                defaultAppend, appender.isAppend());
        assertNotEquals("Default bufferedIO flag should differ from prudent mode forced value",
                defaultBufferedIO, getBufferedIO(appender));
        assertNotEquals("Default immediateFlush flag should differ from prudent mode forced value",
                defaultImmediateFlush, appender.isImmediateFlush());
    }
}
