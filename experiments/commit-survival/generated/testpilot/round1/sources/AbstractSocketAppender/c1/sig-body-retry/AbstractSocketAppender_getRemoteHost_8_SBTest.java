package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

/**
 * Tests for {@link AbstractSocketAppender#getRemoteHost()}.
 */
public class AbstractSocketAppender_getRemoteHost_8_SBTest {

    @Test
    public void testGetRemoteHost() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected OutputStream getOutputStream() {
                // The actual stream is irrelevant for this test.
                return new ByteArrayOutputStream();
            }

            @Override
            protected PrintStream getPST() {
                // The actual PrintStream is irrelevant for this test.
                return new PrintStream(new ByteArrayOutputStream());
            }

            @Override
            protected void append(Object eventObject) {
                // No‑op: we are not testing the append logic here.
            }
        };

        // Verify the default value is null.
        assertNull("Remote host should be null before it is set", appender.getRemoteHost());

        // Set a remote host and verify the getter returns the same value.
        String expectedHost = "test.example.com";
        appender.setRemoteHost(expectedHost);
        assertEquals("Getter should return the value set via setter", expectedHost, appender.getRemoteHost());
    }
}
