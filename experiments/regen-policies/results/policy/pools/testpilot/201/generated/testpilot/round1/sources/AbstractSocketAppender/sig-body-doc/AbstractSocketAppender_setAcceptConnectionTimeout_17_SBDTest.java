package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SBDTest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            public String getRemoteHost() {
                return "localhost";
            }

            @Override
            public int getPort() {
                return 0;
            }

            @Override
            public java.net.InetAddress getRemoteAddress() {
                return null;
            }
        };

        // Access the private field that stores the timeout.
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);

        // Verify the default value (implementation defined, usually 0).
        int defaultTimeout = (int) timeoutField.get(appender);
        // No strict assertion on the default; just ensure we can read it.

        // Set a new timeout and verify that the field is updated.
        int newTimeout = 2500; // milliseconds
        appender.setAcceptConnectionTimeout(newTimeout);
        int actualTimeout = (int) timeoutField.get(appender);

        assertEquals("The acceptConnectionTimeout field should be updated by the setter",
                newTimeout, actualTimeout);
    }
}
