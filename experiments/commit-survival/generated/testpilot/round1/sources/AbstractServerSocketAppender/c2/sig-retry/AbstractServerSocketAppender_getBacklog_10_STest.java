package ch.qos.logback.core.net.server;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getBacklog_10_STest {

    @Test
    public void testGetBacklog() {
        // Minimal concrete subclass that implements all abstract members.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            public void start() {
                // no‑op for the test
            }

            @Override
            public void stop() {
                // no‑op for the test
            }

            @Override
            protected java.net.ServerSocket createServerSocket() throws java.io.IOException {
                // Not needed for this test
                return null;
            }

            @Override
            public Encoder<Object> getPST() {
                // Not needed for this test
                return null;
            }
        };

        // Verify that the getter reflects the value set via the public setter.
        int expectedBacklog = 42;
        appender.setBacklog(expectedBacklog);
        assertEquals("Backlog value should match the one set via setBacklog()",
                expectedBacklog, appender.getBacklog());
    }
}
