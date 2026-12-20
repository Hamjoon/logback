package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.net.InetAddress;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getQueueSize_14_SBTest {

    // Minimal concrete implementation of the abstract class
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        // Abstract method introduced in AbstractSocketAppender that must be implemented
        @Override
        public String getPST() {
            // Any non‑null protocol string is acceptable for the test
            return "TCP";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }
    }

    @Test
    public void testGetQueueSize() {
        TestAppender appender = new TestAppender();

        // Verify default (should be 0 as per the field initialization)
        assertEquals(0, appender.getQueueSize());

        // Set a custom queue size and verify the getter returns it
        int expectedQueueSize = 42;
        appender.setQueueSize(expectedQueueSize);
        assertEquals(expectedQueueSize, appender.getQueueSize());
    }
}
