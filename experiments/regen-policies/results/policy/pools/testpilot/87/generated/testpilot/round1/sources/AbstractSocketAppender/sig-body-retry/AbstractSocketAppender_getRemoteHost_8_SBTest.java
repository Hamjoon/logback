package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getRemoteHost_8_SBTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} used only for testing
     * the {@code getRemoteHost()} accessor. The generic type parameter is set to
     * {@code Object} because the actual event type is irrelevant for this test.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we never actually log anything in this test.
        }

        @Override
        protected PostProcessor<Object> getPST() {
            // Return a no‑op PostProcessor – the implementation is irrelevant for
            // the getRemoteHost() test.
            return new PostProcessor<Object>() {
                @Override
                public void process(Object event) {
                    // No‑op
                }
            };
        }
    }

    @Test
    public void testGetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // 1. When no remote host has been set, the accessor should return null.
        assertNull("Remote host should be null before it is set", appender.getRemoteHost());

        // 2. After setting a remote host, the accessor must return the exact value.
        String expectedHost = "logback.example.org";
        appender.setRemoteHost(expectedHost);
        assertEquals("Remote host should match the value set via setRemoteHost()", expectedHost,
                appender.getRemoteHost());
    }
}
