package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getRemoteHost_8_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the {@code getRemoteHost()} accessor.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing event handling.
        }

        @Override
        protected OutputStream getOutputStream() throws IOException {
            // Return a dummy stream; it will never be used in this test.
            return null;
        }

        @Override
        protected void closeOutputStream() throws IOException {
            // No‑op.
        }

        /**
         * {@link AbstractSocketAppender} declares an abstract {@code getPST()} method.
         * For the purpose of this test we can simply return {@code null}.
         */
        @Override
        protected PrintStream getPST() {
            return null;
        }
    }

    @Test
    public void testGetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // By default the remote host should be null.
        assertNull("Remote host should be null before it is set", appender.getRemoteHost());

        // Set a remote host and verify the getter returns the same value.
        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);
        assertEquals("Remote host getter should return the value set via setRemoteHost",
                     expectedHost, appender.getRemoteHost());
    }
}
