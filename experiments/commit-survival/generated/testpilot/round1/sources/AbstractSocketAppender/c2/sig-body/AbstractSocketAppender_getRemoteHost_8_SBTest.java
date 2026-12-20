package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getRemoteHost_8_SBTest {

    @Test
    public void testGetRemoteHost() {
        // Create a minimal concrete subclass of the abstract appender
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }
        };

        // Define a test host name and set it via the public setter
        String expectedHost = "test.example.com";
        appender.setRemoteHost(expectedHost);

        // Verify that getRemoteHost returns the value that was set
        assertEquals(expectedHost, appender.getRemoteHost());
    }
}
