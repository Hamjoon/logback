package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractSocketAppender#setPort(int)}.
 * The test creates a minimal concrete subclass of {@link AbstractSocketAppender}
 * and verifies that the supplied port value is stored in the private {@code port}
 * field.
 */
public class AbstractSocketAppender_setPort_9_SDTest {

    /**
     * Simple concrete implementation of {@link AbstractSocketAppender}
     * that does nothing but satisfy the abstract {@code append} method.
     */
    private static class DummySocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }
    }

    @Test
    public void testSetPort() throws Exception {
        // Arrange: create the appender instance
        DummySocketAppender appender = new DummySocketAppender();

        // Act: set a known positive port value
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Use reflection to read the private 'port' field from AbstractSocketAppender
        Field portField = AbstractSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        // Assert: the internal field must match the value supplied to setPort
        assertEquals("The port field should be set to the value passed to setPort()", 
                     expectedPort, actualPort);
    }
}
