package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractSocketAppender#setPort(int)}.
 */
public class AbstractSocketAppender_setPort_9_SBTest {

    @Test
    public void testSetPort() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            public void start() {
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op for test
            }

            @Override
            protected ProtocolSocketTransport getPST() {
                // no‑op for test – returning null is sufficient for this test
                return null;
            }
        };

        // Set a specific port value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Use reflection to read the protected 'port' field.
        Field portField = AbstractSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        // Verify that the setter stored the correct value.
        assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
