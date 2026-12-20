package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import java.net.ServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getServerSocketFactory_6_SDTest {

    /**
     * Concrete subclass that simply exposes the protected {@code getServerSocketFactory()}
     * method for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // Abstract methods that are not relevant for this test.
        @Override
        protected void append(Object eventObject) { /* no‑op */ }

        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        /**
         * Public wrapper that delegates to the protected method under test.
         */
        public ServerSocketFactory exposeGetServerSocketFactory() throws Exception {
            return getServerSocketFactory();
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        // Arrange: create the test appender.
        TestAppender appender = new TestAppender();

        // Act: obtain the factory via the exposed method.
        ServerSocketFactory factoryFromAppender = appender.exposeGetServerSocketFactory();

        // Assert: the returned factory should be the default one.
        ServerSocketFactory defaultFactory = ServerSocketFactory.getDefault();
        assertSame("AbstractServerSocketAppender should return the default ServerSocketFactory",
                defaultFactory, factoryFromAppender);
    }
}
