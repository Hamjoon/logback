package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getRemoteHost_8_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * used for testing the {@code getRemoteHost}/{@code setRemoteHost}
     * methods. The abstract {@code getPST()} method is implemented with a
     * dummy body because it is not required for this test.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need a concrete class to instantiate.
        }

        @Override
        protected String getPST() {
            // Dummy implementation – not used in the test.
            return null;
        }
    }

    @Test
    public void testGetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // By default the remote host should be null (no host configured yet).
        assertNull("Remote host should be null before configuration", appender.getRemoteHost());

        // Configure a remote host and verify the getter returns the same value.
        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);
        assertEquals("Remote host getter should return the value set via setter",
                     expectedHost, appender.getRemoteHost());

        // Change the host to another value and verify again.
        String anotherHost = "localhost";
        appender.setRemoteHost(anotherHost);
        assertEquals("Remote host getter should reflect the latest value set",
                     anotherHost, appender.getRemoteHost());
    }
}
