package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setRemoteHost_7_SBTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} used only for testing the
     * {@code setRemoteHost(String)} method. The {@code append} method is a no‑op
     * because the test does not involve any actual logging.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        // AbstractSocketAppender declares this abstract method; a simple stub is enough for the test.
        @Override
        public PostProcessor<Object> getPST() {
            return null;
        }
    }

    @Test
    public void testSetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // default value should be null
        assertNull("Remote host should be null before being set", appender.getRemoteHost());

        // set a non‑null host and verify
        String host = "logback.example.org";
        appender.setRemoteHost(host);
        assertEquals("Remote host should be set to the value passed to setRemoteHost",
                host, appender.getRemoteHost());

        // set null and verify that the field is cleared
        appender.setRemoteHost(null);
        assertNull("Remote host should be null after setting it to null", appender.getRemoteHost());
    }
}
