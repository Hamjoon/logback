package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getBacklog_10_SBTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} that provides
     * no‑op implementations of the abstract server‑related methods. This allows
     * us to instantiate the class and exercise the {@code getBacklog()} accessor.
     */
    private static class TestAppender extends AbstractServerSocketAppender<String> {
        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        @Override
        protected void acceptConnections() {
            // no‑op for testing
        }
    }

    @Test
    public void testGetBacklog() {
        // Arrange: create the concrete appender and set a known backlog value.
        TestAppender appender = new TestAppender();
        int expectedBacklog = 123;
        appender.setBacklog(expectedBacklog);

        // Act: retrieve the backlog via the method under test.
        int actualBacklog = appender.getBacklog();

        // Assert: the returned value must match the one we set.
        assertEquals("The getBacklog() method should return the value set via setBacklog()", 
                     expectedBacklog, actualBacklog);
    }
}
