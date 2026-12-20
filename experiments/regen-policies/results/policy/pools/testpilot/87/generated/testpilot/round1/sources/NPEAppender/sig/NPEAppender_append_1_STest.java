package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.NPEAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class NPEAppender_append_1_STest {

    @Test
    public void testAppend() {
        // Create an instance of the appender for a concrete type (String)
        NPEAppender<String> appender = new NPEAppender<>();
        // The appender must be started before it can be used
        appender.start();

        // 1) Appending a non‑null event must NOT throw any exception
        try {
            appender.doAppend("non‑null event");
        } catch (Exception e) {
            fail("Appending a non‑null event should not throw, but threw: " + e);
        }

        // 2) Appending a null event must throw a NullPointerException
        try {
            appender.doAppend(null);
            fail("Appending a null event should have thrown NullPointerException");
        } catch (NullPointerException npe) {
            // Expected path – optionally verify the message
            assertEquals("eventObject is null", npe.getMessage());
        }

        // Clean up
        appender.stop();
    }
}
