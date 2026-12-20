package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;

import java.net.InetAddress;

/**
 * Test for {@link AbstractServerSocketAppender#getBacklog()}.
 */
public class AbstractServerSocketAppender_getBacklog_10_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for test
        }

        @Override
        protected void stopServer() {
            // no‑op for test
        }

        @Override
        protected void append(Object eventObject) {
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
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public PreSerializationTransformer<Object> getPST() {
            // No transformation needed for this test
            return null;
        }
    }

    @Test
    public void testGetBacklog() {
        TestAppender appender = new TestAppender();

        // The default backlog defined in AbstractServerSocketAppender is 0.
        assertEquals("Default backlog should be 0", 0, appender.getBacklog());

        // Set a custom backlog and verify that the getter returns the same value.
        int expectedBacklog = 42;
        appender.setBacklog(expectedBacklog);
        assertEquals("Backlog getter should return the value set via setter",
                expectedBacklog, appender.getBacklog());
    }
}
