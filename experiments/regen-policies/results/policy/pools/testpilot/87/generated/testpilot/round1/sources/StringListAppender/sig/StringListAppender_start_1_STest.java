package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link StringListAppender}.
 */
public class StringListAppender_start_1_STest {

    @Test
    public void testStart() {
        // Create the appender under test
        StringListAppender<Object> appender = new StringListAppender<>();

        // Verify that the appender is not started before invoking start()
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // Provide a mock Layout – the start() implementation requires a non‑null layout
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);

        // Invoke start()
        appender.start();

        // After a successful start the appender must report being started
        assertTrue("Appender should be started after start() with a layout set", appender.isStarted());

        // The internal string list should be initialised and empty
        assertNotNull("String list must be non‑null after start()", appender.getStringList());
        assertTrue("String list should be empty after start()", appender.getStringList().isEmpty());

        // Starting again must be a no‑op and keep the started state true
        appender.start();
        assertTrue("Appender should remain started after a second start()", appender.isStarted());
    }
}
