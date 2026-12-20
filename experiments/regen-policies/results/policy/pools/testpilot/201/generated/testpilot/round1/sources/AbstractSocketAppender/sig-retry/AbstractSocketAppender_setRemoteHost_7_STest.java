package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.io.PrintStream;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setRemoteHost_7_STest {

    // Minimal concrete implementation of AbstractSocketAppender for testing purposes
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }

        /**
         * AbstractSocketAppender requires a concrete implementation of {@code getPST()}.
         * For the purpose of this test we can safely return {@code null} because the
         * {@code setRemoteHost}/{@code getRemoteHost} logic does not depend on the
         * PrintStream.
         */
        @Override
        protected PrintStream getPST() {
            return null;
        }
    }

    @Test
    public void testSetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify that a normal host name is stored correctly
        String host = "logback.example.com";
        appender.setRemoteHost(host);
        assertEquals("Remote host should be set to the provided value", host, appender.getRemoteHost());

        // Verify that setting the host to null results in a null value
        appender.setRemoteHost(null);
        assertNull("Remote host should be null after setting null", appender.getRemoteHost());
    }
}
