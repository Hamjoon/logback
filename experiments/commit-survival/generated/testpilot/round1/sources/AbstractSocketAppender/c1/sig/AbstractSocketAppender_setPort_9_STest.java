package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link AbstractSocketAppender#setPort(int)}.
 */
public class AbstractSocketAppender_setPort_9_STest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need the object to exist for the test.
        }
    }

    @Test
    public void testSetPort() throws Exception {
        // Arrange: create the concrete appender instance.
        TestSocketAppender appender = new TestSocketAppender();

        // Act: set a specific port value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Assert: the private field "port" now holds the expected value.
        Field portField = AbstractSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);
        assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
