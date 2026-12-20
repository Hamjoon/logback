package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.net.SocketAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setPort_9_SBDTest {

    @Test
    public void testSetPort() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes.
            }

            // AbstractSocketAppender defines an abstract method getPST().
            // For the purpose of this test we can simply return null.
            @Override
            protected SocketAddress getPST() {
                return null;
            }
        };

        // Verify the default port (should be 0 as per Logback's implementation).
        assertEquals(0, appender.getPort());

        // Set a specific port and verify that the getter returns the same value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals(expectedPort, appender.getPort());

        // Setting another value should overwrite the previous one.
        int anotherPort = 54321;
        appender.setPort(anotherPort);
        assertEquals(anotherPort, appender.getPort());
    }
}
