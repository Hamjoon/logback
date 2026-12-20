package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getRemoteHost_8_SDTest {

    /**
     * Minimal concrete implementation of AbstractSocketAppender for testing purposes.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {
        @Override
        protected OutputStream getOutputStream() {
            // Return a dummy stream; the actual content is irrelevant for this test.
            return new ByteArrayOutputStream();
        }
    }

    @Test
    public void testGetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // By default the remote host should be null.
        assertNull("Remote host should be null before it is set", appender.getRemoteHost());

        // Set a remote host and verify that the getter returns the same value.
        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);
        assertEquals("Remote host getter should return the value set via setter",
                     expectedHost, appender.getRemoteHost());

        // Change the remote host to another value and verify again.
        String anotherHost = "localhost";
        appender.setRemoteHost(anotherHost);
        assertEquals("Remote host getter should reflect the most recent value set",
                     anotherHost, appender.getRemoteHost());
    }
}
