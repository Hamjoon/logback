package ch.qos.logback.core.testUtil;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.List;
import java.lang.reflect.Field;

/**
 * Verifies that a {@link StringListAppender} stops recording events after {@code stop()} is called.
 *
 * <p>This version of the test does not depend on Logback‑classic's {@code ILoggingEvent}
 * class.  The {@code StringListAppender} used in the current test suite is generic and
 * stores the raw objects that are appended.  Therefore we append plain {@code String}
 * values and obtain the internal list via reflection (the appender does not expose a
 * public accessor in this version).</p>
 */
public class StringListAppender_stop_2_SBTest {

    @Test
    public void testStop() throws Exception {
        // Create and start the appender
        StringListAppender<String> appender = new StringListAppender<>();
        appender.start();
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Append a message and capture the size before stopping
        appender.doAppend("test-message");
        List<String> listBeforeStop = getInternalList(appender);
        int sizeBeforeStop = listBeforeStop.size();

        // Stop the appender
        appender.stop();
        assertFalse("Appender should be stopped after stop()", appender.isStarted());

        // Attempt to append another message after stop – the list size must not change
        appender.doAppend("another-message");
        List<String> listAfterStop = getInternalList(appender);
        assertEquals("No new events should be recorded after stop()", sizeBeforeStop, listAfterStop.size());
    }

    /**
     * Retrieves the internal {@code List<String>} used by {@link StringListAppender}
     * via reflection.  The field name is {@code list} in the current implementation.
     *
     * @param appender the appender instance
     * @return the internal list that stores appended messages
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private static List<String> getInternalList(StringListAppender<?> appender) throws Exception {
        Field listField = appender.getClass().getDeclaredField("list");
        listField.setAccessible(true);
        return (List<String>) listField.get(appender);
    }
}
