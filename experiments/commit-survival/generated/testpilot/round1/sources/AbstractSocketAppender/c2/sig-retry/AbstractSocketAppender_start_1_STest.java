package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractSocketAppender#start()}.
 */
public class AbstractSocketAppender_start_1_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we never actually log anything in this test.
        }

        @Override
        protected void closeOutputStream() {
            // No‑op – nothing to close.
        }

        /**
         * {@link AbstractSocketAppender} declares this abstract method.
         * For the purpose of the test a {@code null} encoder is sufficient.
         */
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange: create the appender and configure the mandatory properties.
        TestSocketAppender appender = new TestSocketAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(12345);               // any free port – the socket is not opened until first log event.

        // Pre‑condition: the appender must not be started yet.
        assertFalse("Appender should be stopped before start()", appender.isStarted());

        // Act: invoke the method under test.
        appender.start();

        // Assert: the appender reports itself as started.
        assertTrue("Appender should be started after start()", appender.isStarted());

        // Assert: a non‑null connector has been created (the field is private, so we use reflection).
        Field connectorField = AbstractSocketAppender.class.getDeclaredField("connector");
        connectorField.setAccessible(true);
        Object connector = connectorField.get(appender);
        assertNotNull("Connector should have been instantiated by start()", connector);

        // Assert: no error status has been recorded (i.e. start succeeded).
        assertTrue("No error status should be present after successful start",
                appender.getStatusManager().getCopyOfStatusList().stream()
                        .noneMatch(s -> s.getLevel() == Status.ERROR));
    }
}
