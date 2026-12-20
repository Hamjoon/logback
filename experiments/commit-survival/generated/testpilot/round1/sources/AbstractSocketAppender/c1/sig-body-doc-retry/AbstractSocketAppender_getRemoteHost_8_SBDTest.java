package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Test for {@link AbstractSocketAppender#getRemoteHost()}.
 */
public class AbstractSocketAppender_getRemoteHost_8_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the {@code getRemoteHost()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        private final OutputStream dummyOutput = new ByteArrayOutputStream();

        /**
         * {@inheritDoc}
         * <p>
         * The real {@code AbstractSocketAppender} expects a concrete
         * implementation that supplies an {@link OutputStream}.  For the
         * purpose of this unit test we simply return an in‑memory stream.
         * </p>
         */
        @Override
        protected OutputStream getPST() throws IOException {
            // Return a harmless in‑memory stream; the socket is never actually opened.
            return dummyOutput;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not testing event handling here.
        }

        @Override
        public void start() {
            // Prevent the superclass from trying to open a real socket.
            // Just mark the appender as started.
            super.start();
        }

        @Override
        public void stop() {
            // Clean up without touching any real resources.
            super.stop();
        }
    }

    @Test
    public void testGetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // By default the remote host should be null.
        assertNull("Remote host should be null before it is set", appender.getRemoteHost());

        // Set a specific host name and verify that the getter returns it.
        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);
        assertEquals("Getter should return the host that was set", expectedHost, appender.getRemoteHost());
    }
}
