package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoderBase;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getRemoteHost_8_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * needed for testing the {@code remoteHost} property.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected OutputStream getOutputStream() throws IOException {
            // Dummy stream – the test does not send any data.
            return new ByteArrayOutputStream();
        }

        @Override
        protected PatternLayoutEncoderBase<Object> getPST() {
            // The concrete encoder is irrelevant for this test.
            return null;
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
