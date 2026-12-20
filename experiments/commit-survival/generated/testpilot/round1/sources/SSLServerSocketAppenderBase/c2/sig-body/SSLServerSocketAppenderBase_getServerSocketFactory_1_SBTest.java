package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.net.ServerSocketFactory;

/**
 * Tests for {@link SSLServerSocketAppenderBase#getServerSocketFactory()}.
 */
public class SSLServerSocketAppenderBase_getServerSocketFactory_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code getServerSocketFactory}
     * and allows the {@code socketFactory} field to be set.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase {
        // expose the protected method
        ServerSocketFactory exposeGetServerSocketFactory() {
            return super.getServerSocketFactory();
        }

        // allow test code to set the protected field
        void setSocketFactory(ServerSocketFactory factory) {
            this.socketFactory = factory;
        }

        // The abstract start/stop methods are not needed for this test,
        // but we must provide implementations because the superclass is abstract.
        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }
    }

    @Test
    public void testGetServerSocketFactory() {
        // Arrange: create a mock ServerSocketFactory and inject it into the appender
        ServerSocketFactory mockFactory = Mockito.mock(ServerSocketFactory.class);
        TestAppender appender = new TestAppender();
        appender.setSocketFactory(mockFactory);

        // Act: retrieve the factory via the protected method
        ServerSocketFactory returnedFactory = appender.exposeGetServerSocketFactory();

        // Assert: the returned instance is the same one that was injected
        assertThat("Returned ServerSocketFactory should be the same instance that was set",
                returnedFactory, Matchers.sameInstance(mockFactory));
    }
}
