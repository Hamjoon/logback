package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setRemoteHost_7_STest {

    @Test
    public void testSetRemoteHost() {
        // Create a minimal concrete instance of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            // No additional behaviour required for this test.
        };

        // Verify default value is null.
        assertNull("Remote host should be null before setting", appender.getRemoteHost());

        // Set a non‑null host and verify it is stored correctly.
        String host = "logback.example.org";
        appender.setRemoteHost(host);
        assertEquals("Remote host should be set to the provided value", host, appender.getRemoteHost());

        // Set the host to null and verify the field is cleared.
        appender.setRemoteHost(null);
        assertNull("Remote host should be null after setting to null", appender.getRemoteHost());
    }
}
