package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Tests for {@link AbstractSocketAppender#getRemoteHost()}.
 */
public class AbstractSocketAppender_getRemoteHost_8_STest {

    /**
     * A minimal concrete implementation of {@link AbstractSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected OutputStream getOutputStream() throws IOException {
            // Return a dummy stream; not used in this test
            return null;
        }
    }

    @Test
    public void testGetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // By default Logback uses "localhost" as the remote host.
        assertEquals("localhost", appender.getRemoteHost());

        // Change the remote host and verify the getter reflects the new value.
        String customHost = "my.custom.host.example.com";
        appender.setRemoteHost(customHost);
        assertEquals(customHost, appender.getRemoteHost());
    }
}
