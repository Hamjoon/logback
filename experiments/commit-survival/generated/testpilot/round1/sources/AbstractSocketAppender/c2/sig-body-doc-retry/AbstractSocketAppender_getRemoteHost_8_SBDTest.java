package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PostProcessor;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class AbstractSocketAppender_getRemoteHost_8_SBDTest {

    @Test
    public void testGetRemoteHost() {
        TestAppender appender = new TestAppender();

        // By default the remote host should be null
        assertNull("Remote host should be null before being set", appender.getRemoteHost());

        // Set a remote host and verify the getter returns the same value
        appender.setRemoteHost("example.com");
        assertEquals("example.com", appender.getRemoteHost());

        // Change the remote host to another value and verify again
        appender.setRemoteHost("127.0.0.1");
        assertThat(appender.getRemoteHost(), Matchers.is("127.0.0.1"));
    }

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected PostProcessor<Object> getPST() {
            // No post‑processor needed for this test
            return null;
        }
    }
}
