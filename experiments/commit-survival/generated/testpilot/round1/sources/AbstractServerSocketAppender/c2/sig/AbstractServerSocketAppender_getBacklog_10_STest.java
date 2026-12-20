package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getBacklog_10_STest {

    @Test
    public void testGetBacklog() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void start() {
                // no‑op for test
            }

            @Override
            protected void stop() {
                // no‑op for test
            }

            @Override
            protected java.net.ServerSocket createServerSocket() throws java.io.IOException {
                // Not needed for this test
                return null;
            }
        };

        // Verify that the getter reflects the value set via the public setter.
        int expectedBacklog = 42;
        appender.setBacklog(expectedBacklog);
        assertEquals("Backlog value should match the one set via setBacklog()", expectedBacklog, appender.getBacklog());
    }
}
