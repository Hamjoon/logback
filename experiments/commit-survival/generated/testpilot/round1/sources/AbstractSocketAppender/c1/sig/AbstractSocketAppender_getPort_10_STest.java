package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 * Test class for {@link AbstractSocketAppender#getPort()}.
 */
public class AbstractSocketAppender_getPort_10_STest {

    /**
     * Simple concrete implementation of {@link AbstractSocketAppender} used only for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing the actual appending behaviour.
        }

        @Override
        protected InetAddress getRemoteHostAddress() {
            try {
                // Return a harmless address; the actual value is irrelevant for this test.
                return InetAddress.getByName("localhost");
            } catch (UnknownHostException e) {
                // Should never happen in a test environment.
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testGetPort() {
        // Arrange: create the concrete appender and set a known port value.
        TestSocketAppender appender = new TestSocketAppender();
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Act: retrieve the port via the method under test.
        int actualPort = appender.getPort();

        // Assert: the returned port must match the value that was set.
        assertEquals("The port returned by getPort() should match the value set via setPort()", 
                     expectedPort, actualPort);
    }
}
