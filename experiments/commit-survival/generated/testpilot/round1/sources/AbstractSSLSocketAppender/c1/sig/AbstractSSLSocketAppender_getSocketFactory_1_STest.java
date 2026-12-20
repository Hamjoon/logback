package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.SocketFactory;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSocketFactory()}.
 */
public class AbstractSSLSocketAppender_getSocketFactory_1_STest {

    /**
     * Concrete subclass that exposes the protected {@code getSocketFactory()} method.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        // Minimal implementation of abstract methods
        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        /**
         * Public wrapper that delegates to the protected method in the superclass.
         */
        public SocketFactory exposeGetSocketFactory() {
            return super.getSocketFactory();
        }
    }

    @Test
    public void testGetSocketFactory() {
        // 1. When no SSLConfiguration is set, the method should return null.
        TestAppender appender = new TestAppender();
        assertNull("SocketFactory should be null when SSLConfiguration is not set",
                appender.exposeGetSocketFactory());

        // 2. When an SSLConfiguration is supplied, the method should return the
        //    SocketFactory provided by that configuration.
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);
        Mockito.when(mockSslConfig.getSocketFactory()).thenReturn(mockFactory);

        appender.setSSLConfiguration(mockSslConfig);
        SocketFactory resultFactory = appender.exposeGetSocketFactory();

        assertNotNull("SocketFactory should not be null after SSLConfiguration is set", resultFactory);
        assertSame("SocketFactory should be the one supplied by SSLConfiguration",
                mockFactory, resultFactory);
    }
}
