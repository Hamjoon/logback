package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#getBacklog()}.
 */
public class AbstractServerSocketAppender_getBacklog_10_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for test
        }

        @Override
        protected void stopServer() {
            // no‑op for test
        }

        @Override
        public String getRemoteHost() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        @Override
        public java.net.InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getServerPort() {
            return 0;
        }
    }

    @Test
    public void testGetBacklog() throws Exception {
        // Arrange: create appender and set a known backlog value via reflection
        TestServerSocketAppender appender = new TestServerSocketAppender();
        int expectedBacklog = 42;

        Field backlogField = AbstractServerSocketAppender.class.getDeclaredField("backlog");
        backlogField.setAccessible(true);
        backlogField.setInt(appender, expectedBacklog);

        // Act: retrieve the backlog using the method under test
        int actualBacklog = appender.getBacklog();

        // Assert: the returned value matches the one we set
        assertEquals("The getBacklog() method should return the value stored in the backlog field",
                     expectedBacklog, actualBacklog);
    }
}
