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
        // Use a concrete implementation of AbstractSocketAppender to avoid having to
        // implement all abstract methods ourselves.  SocketAppender is a standard
        // concrete subclass provided by Logback.
        SocketAppender<Object> appender = new SocketAppender<>();

        // Access the private field that stores the timeout.
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);

        // Verify the default value (implementation defined, usually 0).
        // No strict assertion on the default; just ensure we can read it.
        @SuppressWarnings("unused")
        int defaultTimeout = (int) timeoutField.get(appender);

        // Set a new timeout and verify that the field is updated.
        int newTimeout = 2500; // milliseconds
        appender.setAcceptConnectionTimeout(newTimeout);
        int actualTimeout = (int) timeoutField.get(appender);

        assertEquals("The acceptConnectionTimeout field should be updated by the setter",
                newTimeout, actualTimeout);
    }
}
