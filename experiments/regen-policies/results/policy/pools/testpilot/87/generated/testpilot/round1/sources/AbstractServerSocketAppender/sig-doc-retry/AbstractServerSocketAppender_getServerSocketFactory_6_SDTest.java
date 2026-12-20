package ch.qos.logback.core.net.server;

import javax.net.ServerSocketFactory;
import java.net.ServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_SDTest {

    // Minimal concrete subclass that exposes the protected method
    static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        // AbstractServerSocketAppender defines an abstract getPST() method.
        // For the purpose of this test we can return null – the method is never used.
        @Override
        protected ServerSocket getPST() {
            return null;
        }

        // Public wrapper to call the protected method under test
        public ServerSocketFactory exposeGetServerSocketFactory() throws Exception {
            return super.getServerSocketFactory();
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        TestAppender appender = new TestAppender();
        ServerSocketFactory factory = appender.exposeGetServerSocketFactory();

        assertNotNull("Factory should not be null", factory);
        assertSame("Factory should be the default ServerSocketFactory",
                ServerSocketFactory.getDefault(), factory);
    }
}
