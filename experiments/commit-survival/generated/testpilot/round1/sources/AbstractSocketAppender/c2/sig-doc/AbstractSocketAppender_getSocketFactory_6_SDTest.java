package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.net.SocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SDTest {

    /**
     * Concrete subclass of {@link AbstractSocketAppender} that simply
     * provides the minimal abstract contract required for instantiation.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        // Minimal implementation of the abstract contract
        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0; // dummy port – we never actually open a socket in this test
        }

        // Expose the protected getSocketFactory() for testing
        SocketFactory exposeSocketFactory() {
            return getSocketFactory();
        }

        // The remaining abstract methods from AppenderBase are already implemented,
        // so no further overrides are necessary for this test.
    }

    @Test
    public void testGetSocketFactory() {
        TestSocketAppender appender = new TestSocketAppender();

        // Invoke the method under test
        SocketFactory socketFactory = appender.exposeSocketFactory();

        // Verify that a non‑null factory is returned
        assertNotNull("SocketFactory should not be null", socketFactory);

        // Verify that the returned factory is the platform default
        SocketFactory defaultFactory = SocketFactory.getDefault();
        assertSame("SocketFactory should be the platform default instance",
                defaultFactory, socketFactory);
    }
}
