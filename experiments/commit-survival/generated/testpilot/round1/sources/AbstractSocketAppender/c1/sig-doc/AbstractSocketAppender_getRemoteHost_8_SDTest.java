package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getRemoteHost_8_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the {@code getRemoteHost()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually send anything.
        }
    }

    @Test
    public void testGetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // Define a sample remote host and set it via the public setter.
        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);

        // Verify that the getter returns the same value that was set.
        assertEquals("The remote host returned by getRemoteHost() should match the value set via setRemoteHost().",
                     expectedHost, appender.getRemoteHost());
    }
}
