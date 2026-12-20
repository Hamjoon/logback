package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.ServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractServerSocketAppender#getServerSocketFactory()}.
 */
public class AbstractServerSocketAppender_getServerSocketFactory_6_STest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required to instantiate the abstract class for testing.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        @Override
        protected ServerSocket buildServerSocket(ServerSocketFactory factory) throws IOException {
            // Not needed for this test; return null.
            return null;
        }
    }

    @Test
    public void testGetServerSocketFactory() throws Exception {
        // Create the concrete appender.
        TestAppender appender = new TestAppender();

        // 1. When no custom factory is set, the default factory should be returned.
        ServerSocketFactory defaultFactory = ServerSocketFactory.getDefault();
        ServerSocketFactory returnedDefault = appender.getServerSocketFactory();
        assertSame("Expected the default ServerSocketFactory when none is configured",
                defaultFactory, returnedDefault);

        // 2. After setting a custom factory, the same instance should be returned.
        ServerSocketFactory customFactory = Mockito.mock(ServerSocketFactory.class);
        appender.setServerSocketFactory(customFactory);
        ServerSocketFactory returnedCustom = appender.getServerSocketFactory();
        assertSame("Expected the custom ServerSocketFactory after it has been set",
                customFactory, returnedCustom);
    }
}
