package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setRemoteHost_7_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required only for exercising the {@code setRemoteHost} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        /**
         * {@link AbstractSocketAppender} expects subclasses to provide an
         * {@code OutputStream} via the {@code getPST()} method (the name
         * comes from the original Logback source).  For the purpose of this
         * test we simply return a {@link ByteArrayOutputStream}.
         */
        @Override
        protected OutputStream getPST() {
            return new ByteArrayOutputStream();
        }

        @Override
        public void start() {
            // No‑op – we do not need the full start‑up logic for this test.
        }

        @Override
        public void stop() {
            // No‑op – we do not need the full shutdown logic for this test.
        }
    }

    @Test
    public void testSetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // Verify the default is null before any configuration.
        assertNull("Remote host should be null before being set", appender.getRemoteHost());

        // Set a new remote host and verify the setter updates the internal state.
        String expectedHost = "logback.example.org";
        appender.setRemoteHost(expectedHost);
        assertEquals("Remote host should be updated by setRemoteHost",
                     expectedHost, appender.getRemoteHost());
    }
}
