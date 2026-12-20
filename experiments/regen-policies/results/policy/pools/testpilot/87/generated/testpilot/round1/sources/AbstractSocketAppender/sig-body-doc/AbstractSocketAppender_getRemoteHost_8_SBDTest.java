package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getRemoteHost_8_SBDTest {

    /**
     * Minimal concrete implementation of AbstractSocketAppender needed for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected OutputStream getOutputStream() throws IOException {
            // Return a dummy stream; the actual content is irrelevant for this test.
            return new ByteArrayOutputStream();
        }

        @Override
        public void start() {
            // No‑op: we do not open a real socket in this unit test.
        }

        @Override
        public void stop() {
            // No‑op.
        }
    }

    @Test
    public void testGetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // By default the remoteHost property should be null.
        assertNull("Remote host should be null before it is set", appender.getRemoteHost());

        // Set a remote host and verify that the getter returns the same value.
        String expectedHost = "localhost";
        appender.setRemoteHost(expectedHost);
        assertEquals("Remote host getter should return the value set via setter",
                     expectedHost, appender.getRemoteHost());
    }
}
