package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import java.io.IOException;
import java.net.ServerSocket;
import javax.net.ServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_SBTest {

    /**
     * Concrete subclass that makes the protected {@code getServerSocketFactory()}
     * method visible for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test
        }

        @Override
        protected ServerSocket buildServerSocket(ServerSocketFactory factory) throws IOException {
            // Not used in this test; returning null is acceptable
            return null;
        }

        /**
         * The original Logback class declares an additional abstract method
         * {@code getPST()}.  The exact contract is not relevant for this test,
         * therefore we provide a minimal stub implementation.
         */
        @Override
        protected int getPST() {
            // Return a dummy value – the test never uses it.
            return 0;
        }

        /**
         * Exposes the protected method so the test can call it directly.
         */
        public ServerSocketFactory exposeGetServerSocketFactory() throws Exception {
            return super.getServerSocketFactory();
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        TestAppender appender = new TestAppender();

        // Invoke the method under test
        ServerSocketFactory factory = appender.exposeGetServerSocketFactory();

        // Verify that a non‑null factory is returned and that it is the default instance
        assertNotNull("Factory should not be null", factory);
        assertSame("Factory should be the default ServerSocketFactory",
                ServerSocketFactory.getDefault(), factory);
    }
}
