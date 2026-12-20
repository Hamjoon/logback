package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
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
        protected void closeOutputStream() throws IOException {
            // No real socket is used, so nothing to close.
        }

        @Override
        protected PST getPST() {
            // PST is not needed for this test; returning null is sufficient.
            return null;
        }

        @Override
        public void start() {
            // Use the default start logic; it does not depend on a real socket.
            super.start();
        }
    }

    @Test
    public void testSetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify default is null
        assertNull("Remote host should be null before being set", appender.getRemoteHost());

        // Set a normal host name and verify
        String host = "logback.example.org";
        appender.setRemoteHost(host);
        assertEquals("Remote host should be set to the provided value", host, appender.getRemoteHost());

        // Set to another value (including an empty string) and verify
        String anotherHost = "";
        appender.setRemoteHost(anotherHost);
        assertEquals("Remote host should accept empty strings", anotherHost, appender.getRemoteHost());

        // Set to null and verify that the field becomes null again
        appender.setRemoteHost(null);
        assertNull("Remote host should be null after setting null", appender.getRemoteHost());
    }
}
