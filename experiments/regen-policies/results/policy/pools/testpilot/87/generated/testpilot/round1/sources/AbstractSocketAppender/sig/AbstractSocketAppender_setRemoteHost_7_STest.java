package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setRemoteHost_7_STest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete class to invoke setRemoteHost / getRemoteHost
        }
    }

    @Test
    public void testSetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // Initially the remote host should be null
        assertNull("Remote host should be null before being set", appender.getRemoteHost());

        // Set a non‑null host and verify it is stored correctly
        String host = "example.com";
        appender.setRemoteHost(host);
        assertEquals("Remote host should match the value set", host, appender.getRemoteHost());

        // Set the host to null and verify the field is cleared
        appender.setRemoteHost(null);
        assertNull("Remote host should be null after setting null", appender.getRemoteHost());
    }
}
