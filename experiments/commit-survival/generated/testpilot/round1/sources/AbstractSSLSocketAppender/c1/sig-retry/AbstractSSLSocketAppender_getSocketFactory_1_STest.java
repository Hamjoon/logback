package ch.qos.logback.core.net;

import ch.qos.logback.core.encoder.PatternLayoutEncoder;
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
     * Concrete subclass that exposes the protected {@code getSocketFactory()} method
     * and implements the abstract members required by {@link AbstractSSLSocketAppender}.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        // ---------------------------------------------------------------------
        // AbstractSocketAppender requires an implementation of getPST().
        // The concrete type used by Logback is {@link PatternLayoutEncoder},
        // but for the purpose of this test a simple {@code null} implementation
        // is sufficient.
        // ---------------------------------------------------------------------
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }

        // Minimal implementation of abstract methods from AbstractAppender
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

    /**
     * Simple concrete {@link SSLConfiguration} that returns a supplied
     * {@link SocketFactory}. This avoids the need to mock a method that may
     * not be present (or may be protected) in the real class.
     */
    private static class TestSSLConfiguration extends SSLConfiguration {
        private final SocketFactory socketFactory;

        TestSSLConfiguration(SocketFactory socketFactory) {
            this.socketFactory = socketFactory;
        }

        @Override
        public SocketFactory getSocketFactory() {
            return socketFactory;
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
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);
        SSLConfiguration testSslConfig = new TestSSLConfiguration(mockFactory);

        // The setter in AbstractSSLSocketAppender follows the bean‑style naming
        // convention: setSslConfiguration (lower‑case “s” after “set”).
        appender.setSslConfiguration(testSslConfig);

        SocketFactory resultFactory = appender.exposeGetSocketFactory();

        assertNotNull("SocketFactory should not be null after SSLConfiguration is set", resultFactory);
        assertSame("SocketFactory should be the one supplied by SSLConfiguration",
                mockFactory, resultFactory);
    }
}
