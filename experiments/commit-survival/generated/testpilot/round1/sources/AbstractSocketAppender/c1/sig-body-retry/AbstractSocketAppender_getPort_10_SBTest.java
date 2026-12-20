package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getPort_10_SBTest {

    // Minimal concrete subclass of AbstractSocketAppender for testing purposes
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public void setRemoteHost(String remoteHost) {
            // no‑op for test
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for test
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        // The abstract method that caused the compilation error.
        // Its exact signature in the current Logback version is
        // `public abstract String getPST();`. Implement it as a no‑op.
        @Override
        public String getPST() {
            return null;
        }
    }

    @Test
    public void testGetPort() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify default port (should be 0 as per AbstractSocketAppender's field initialization)
        assertEquals(0, appender.getPort());

        // Set a custom port and verify that getPort returns the same value
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        assertEquals(expectedPort, appender.getPort());
    }
}
