package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;

/**
 * Tests for {@link AbstractSocketAppender#getRemoteHost()}.
 */
public class AbstractSocketAppender_getRemoteHost_8_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected OutputStream getOutputStream() {
            // No actual network I/O is needed for this test.
            return null;
        }

        @Override
        protected AbstractSocketAppender.PST getPST() {
            // The PST (Protocol Socket Transport) is not needed for this test.
            return null;
        }

        @Override
        public void start() {
            // No‑op – we are only interested in the getter/setter behaviour.
        }

        @Override
        public void stop() {
            // No‑op.
        }
    }

    @Test
    public void testGetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // By default the remote host should be null.
        assertNull("Remote host should be null before it is set", appender.getRemoteHost());

        // Set a remote host and verify the getter returns the same value.
        String expectedHost = "logback.example.org";
        appender.setRemoteHost(expectedHost);
        assertEquals("Remote host getter should return the value set via setter",
                     expectedHost, appender.getRemoteHost());

        // Change the value and verify the getter reflects the new value.
        String anotherHost = "another.host";
        appender.setRemoteHost(anotherHost);
        assertEquals("Remote host getter should reflect the most recent value",
                     anotherHost, appender.getRemoteHost());
    }
}
