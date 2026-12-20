package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_setPrudent_11_STest {

    @Test
    public void testSetPrudent() {
        // Create a FileAppender instance (generic type is irrelevant for this test)
        FileAppender<Object> appender = new FileAppender<>();

        // Initialise the appender with non‑default values
        appender.setAppend(false);
        appender.setBufferedIO(true);
        appender.setImmediateFlush(false);
        appender.setPrudent(false); // explicit false to be sure

        // Verify the initial state
        assertFalse(appender.isPrudent());
        assertFalse(appender.isAppend());
        assertTrue(appender.isBufferedIO());
        assertFalse(appender.isImmediateFlush());

        // Switch to prudent mode
        appender.setPrudent(true);

        // In prudent mode the following invariants must hold:
        // - prudent flag is true
        // - append is forced to true
        // - bufferedIO is forced to false
        // - immediateFlush is forced to true
        assertTrue(appender.isPrudent());
        assertTrue(appender.isAppend());
        assertFalse(appender.isBufferedIO());
        assertTrue(appender.isImmediateFlush());

        // Switching back to non‑prudent should NOT automatically revert the other flags
        // (the contract of setPrudent(false) is only to clear the prudent flag)
        appender.setPrudent(false);
        assertFalse(appender.isPrudent());
        // The other flags remain as they were set by the previous prudent activation
        assertTrue(appender.isAppend());
        assertFalse(appender.isBufferedIO());
        assertTrue(appender.isImmediateFlush());
    }
}
