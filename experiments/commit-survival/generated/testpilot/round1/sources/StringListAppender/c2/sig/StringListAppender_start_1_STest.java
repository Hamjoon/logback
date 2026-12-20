package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.StringListAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringListAppender_start_1_STest {

    @Test
    public void testStart() {
        // Arrange: create a fresh appender instance
        StringListAppender appender = new StringListAppender();

        // Pre‑condition checks
        assertFalse("Appender should not be started before start() is called", appender.isStarted());
        assertNull("Internal list should be null before start()", appender.getStringList());

        // Act: start the appender
        appender.start();

        // Assert: appender is now started
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Assert: internal list is initialised and empty
        assertNotNull("Internal list must be initialised by start()", appender.getStringList());
        assertTrue("Internal list must be empty after start()", appender.getStringList().isEmpty());

        // Act again: call start() a second time to ensure idempotence
        appender.start();

        // Assert: state remains consistent
        assertTrue("Appender should remain started after a second start()", appender.isStarted());
        assertNotNull("Internal list must still be non‑null after a second start()", appender.getStringList());
        assertTrue("Internal list must still be empty after a second start()", appender.getStringList().isEmpty());
    }
}
