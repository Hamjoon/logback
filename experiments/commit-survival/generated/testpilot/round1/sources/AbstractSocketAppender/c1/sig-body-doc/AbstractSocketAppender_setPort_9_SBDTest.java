package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractSocketAppender#setPort(int)}.
 * The test creates a minimal concrete subclass of the abstract class,
 * invokes {@code setPort} and verifies that the internal {@code port}
 * field is updated accordingly.
 */
public class AbstractSocketAppender_setPort_9_SBDTest {

    @Test
    public void testSetPort() {
        // Create a minimal concrete implementation of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            public void start() {
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }
        };

        int expectedPort = 54321;
        appender.setPort(expectedPort);

        // Verify that the protected field 'port' now holds the expected value.
        try {
            Field portField = AbstractSocketAppender.class.getDeclaredField("port");
            portField.setAccessible(true);
            int actualPort = (int) portField.get(appender);
            assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access the 'port' field via reflection: " + e);
        }
    }
}
