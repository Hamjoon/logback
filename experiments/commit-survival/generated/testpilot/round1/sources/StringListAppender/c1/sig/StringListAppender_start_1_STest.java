// Use this package and copy the imports your test needs.
package ch.qos.logback.core.testUtil;

// ch.qos.logback.core.testUtil.StringListAppender
// public void start()
import ch.qos.logback.core.testUtil.StringListAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringListAppender_start_1_STest {

    @Test
    public void testStart() {
        // Create a fresh instance – it should not be started yet.
        StringListAppender appender = new StringListAppender();
        assertFalse("Appender should not be started before start()", appender.isStarted());

        // Invoke the method under test.
        appender.start();

        // Verify that the appender reports itself as started.
        assertTrue("Appender should be started after start()", appender.isStarted());

        // The internal list that collects logged strings must be non‑null and empty.
        assertNotNull("String list should be initialized after start()", appender.getStringList());
        assertTrue("String list should be empty after start()", appender.getStringList().isEmpty());
    }
}
