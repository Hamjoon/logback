package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;

/**
 * Tests for {@link AbstractSocketAppender#setRemoteHost(String)}.
 */
public class AbstractSocketAppender_setRemoteHost_7_SBDTest {

    /**
     * Simple concrete subclass of {@link AbstractSocketAppender} that
     * provides the minimal abstract contract needed for instantiation.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        private final ByteArrayOutputStream baos = new ByteArrayOutputStream();

        @Override
        protected OutputStream getOutputStream() {
            // Return a harmless in‑memory stream – the actual output is irrelevant for this test.
            return baos;
        }

        @Override
        public void start() {
            // Use the default start logic; it does not depend on a real socket.
            super.start();
        }

        /**
         * Exposes the protected {@code remoteHost} field for verification.
         */
        public String getRemoteHostValue() {
            return this.remoteHost;
        }
    }

    @Test
    public void testSetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify default is null
        assertNull("Remote host should be null before being set", appender.getRemoteHostValue());

        // Set a normal host name and verify
        String host = "logback.example.org";
        appender.setRemoteHost(host);
        assertEquals("Remote host should be set to the provided value", host, appender.getRemoteHostValue());

        // Set to another value (including an empty string) and verify
        String anotherHost = "";
        appender.setRemoteHost(anotherHost);
        assertEquals("Remote host should accept empty strings", anotherHost, appender.getRemoteHostValue());

        // Set to null and verify that the field becomes null again
        appender.setRemoteHost(null);
        assertNull("Remote host should be null after setting null", appender.getRemoteHostValue());
    }
}
