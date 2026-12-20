package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.NPEAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class NPEAppender_append_1_STest {

    @Test
    public void testAppend() {
        // Create an instance of the NPEAppender for a simple String event type.
        NPEAppender<String> appender = new NPEAppender<>();
        // The appender must be started before it can accept events.
        appender.start();

        // 1. Appending a non‑null event should succeed without throwing.
        try {
            appender.append("test-event");
        } catch (Exception e) {
            fail("Appending a non‑null event should not throw, but got: " + e);
        }

        // 2. Appending a null event must result in a NullPointerException.
        try {
            appender.append(null);
            fail("Appending a null event should have thrown NullPointerException");
        } catch (NullPointerException expected) {
            // Expected path – the test passes.
        }
    }
}
