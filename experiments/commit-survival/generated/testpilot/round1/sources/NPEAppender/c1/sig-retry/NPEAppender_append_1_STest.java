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
        assertDoesNotThrow(() -> appender.append("test-event"));

        // 2. Appending a null event must result in a NullPointerException.
        assertThrows(NullPointerException.class, () -> appender.append(null));
    }

    /**
     * JUnit 4 does not provide {@code assertDoesNotThrow}, so we implement a small
     * helper that fails the test if any {@link Throwable} is thrown.
     */
    private static void assertDoesNotThrow(Runnable runnable) {
        try {
            runnable.run();
        } catch (Throwable t) {
            fail("Expected no exception, but got: " + t);
        }
    }
}
