package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class AbstractSocketAppender_getRemoteHost_8_SBTest {

    @Test
    public void testGetRemoteHost() {
        // Create a minimal concrete subclass of the abstract appender.
        // The only abstract method in AbstractSocketAppender is getPST(),
        // which we implement by returning a dummy OutputStream.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            @Override
            protected OutputStream getPST() throws IOException {
                // Return a harmless in‑memory stream; the test never writes to it.
                return new ByteArrayOutputStream();
            }
        };

        // Define a test host name and set it via the public setter
        String expectedHost = "test.example.com";
        appender.setRemoteHost(expectedHost);

        // Verify that getRemoteHost returns the value that was set
        assertEquals(expectedHost, appender.getRemoteHost());
    }
}
