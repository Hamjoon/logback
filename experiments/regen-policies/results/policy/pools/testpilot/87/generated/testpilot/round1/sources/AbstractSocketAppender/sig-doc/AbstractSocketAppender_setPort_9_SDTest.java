package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setPort_9_SDTest {

    // Minimal concrete implementation of the abstract class so we can instantiate it.
    private static class DummyAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    @Test
    public void testSetPort() throws Exception {
        DummyAppender appender = new DummyAppender();

        // Use reflection to access the private 'port' field defined in AbstractSocketAppender
        Field portField = AbstractSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);

        // 1. Set a typical positive port and verify
        appender.setPort(12345);
        assertEquals("Port should be set to 12345", 12345, portField.getInt(appender));

        // 2. Set zero (edge case) and verify
        appender.setPort(0);
        assertEquals("Port should be set to 0", 0, portField.getInt(appender));

        // 3. Set a negative value (even though the Javadoc says positive) and verify
        appender.setPort(-1);
        assertEquals("Port should be set to -1", -1, portField.getInt(appender));
    }
}
