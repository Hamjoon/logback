package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setPort_9_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiating the abstract class in the test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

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
        public String getRemoteHost() {
            return null;
        }

        @Override
        public void setRemoteHost(String host) {
            // no‑op for test
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public void setRemotePort(int port) {
            // no‑op for test
        }
    }

    @Test
    public void testSetPort() {
        TestAppender appender = new TestAppender();

        // Verify default (unset) port is 0 (the typical default in Logback)
        assertEquals(0, appender.getPort());

        // Set a valid positive port and verify the getter reflects the change
        int firstPort = 12345;
        appender.setPort(firstPort);
        assertEquals(firstPort, appender.getPort());

        // Change to another valid port and verify again
        int secondPort = 54321;
        appender.setPort(secondPort);
        assertEquals(secondPort, appender.getPort());

        // Setting port to 0 (meaning “any available port”) should be accepted
        appender.setPort(0);
        assertEquals(0, appender.getPort());
    }
}
