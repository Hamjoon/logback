package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getBacklog_10_SBTest {

    // Minimal concrete implementation of the abstract class for testing purposes
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void startServer() {
            // no‑op
        }

        @Override
        protected void stopServer() {
            // no‑op
        }

        @Override
        public int getLocalPort() {
            return 0; // dummy value
        }
    }

    @Test
    public void testGetBacklog() {
        TestAppender appender = new TestAppender();

        // Verify the default backlog (should be 0 as per the field's default initialization)
        assertEquals(0, appender.getBacklog());

        // Set a specific backlog value and verify that the getter returns it
        int expectedBacklog = 128;
        appender.setBacklog(expectedBacklog);
        assertEquals(expectedBacklog, appender.getBacklog());
    }
}
