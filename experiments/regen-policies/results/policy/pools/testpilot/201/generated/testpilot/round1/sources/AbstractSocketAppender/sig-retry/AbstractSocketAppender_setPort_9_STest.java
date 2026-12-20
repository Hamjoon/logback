package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link AbstractSocketAppender#setPort(int)}.
 * <p>
 * The original test tried to use {@code SocketAppender}, which is not
 * available in the test class‑path.  Instead we create a minimal concrete
 * subclass of {@code AbstractSocketAppender} that implements the required
 * {@code append} method.  This allows us to instantiate the appender and
 * verify that the protected {@code port} field is correctly updated by
 * {@code setPort}.
 * </p>
 */
public class AbstractSocketAppender_setPort_9_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * used only for testing the {@code setPort} behaviour.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need a concrete class to instantiate.
        }
    }

    @Test
    public void testSetPort() throws Exception {
        // Create a concrete instance of a subclass of AbstractSocketAppender
        TestAppender appender = new TestAppender();

        // Access the protected 'port' field via reflection
        Field portField = AbstractSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);

        // Verify the default value (should be 0 before any configuration)
        int defaultPort = (int) portField.get(appender);
        assertEquals("Default port should be 0", 0, defaultPort);

        // Set a new port value
        int newPort = 12345;
        appender.setPort(newPort);

        // Verify that the internal field was updated accordingly
        int actualPort = (int) portField.get(appender);
        assertEquals("Port should be updated to the value passed to setPort()", newPort, actualPort);
    }
}
