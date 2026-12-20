package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import javax.net.ServerSocketFactory;
import java.net.ServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_SBTest {

    // Minimal concrete subclass to expose the protected method
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        // Abstract method required by AbstractServerSocketAppender
        @Override
        protected ServerSocket getPST() {
            // no‑op implementation for testing purposes
            return null;
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        TestAppender appender = new TestAppender();

        // Invoke the protected method
        ServerSocketFactory factory = appender.getServerSocketFactory();

        // Verify that a non‑null factory is returned and it is the default instance
        assertNotNull("ServerSocketFactory should not be null", factory);
        assertSame("Should return the default ServerSocketFactory",
                ServerSocketFactory.getDefault(),
                factory);
    }
}
