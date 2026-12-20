package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_getSocketFactory_1_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that exposes the protected {@code getSocketFactory()} method for testing.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for test
        }

        @Override
        public void start() {
            // No‑op for test
        }

        @Override
        public void stop() {
            // No‑op for test
        }

        /** Expose the protected method as public for the test. */
        public ConfigurableSSLSocketFactory getSocketFactoryPublic() {
            return (ConfigurableSSLSocketFactory) super.getSocketFactory();
        }
    }

    @Test
    public void testGetSocketFactory() {
        // Arrange: create appender and configure SSL settings
        TestAppender appender = new TestAppender();

        SSLConfiguration sslConfig = new SSLConfiguration();
        // (optional) set a distinctive property to be sure we get the same instance back
        sslConfig.setKeyStore("testKeystore");
        sslConfig.setKeyStorePassword("testPassword");

        SSLParametersConfiguration paramsConfig = new SSLParametersConfiguration();
        // (optional) set a distinctive property
        paramsConfig.setEnabledProtocols(new String[] { "TLSv1.2" });

        appender.setSslConfiguration(sslConfig);
        appender.setSslParametersConfiguration(paramsConfig);

        // Act: obtain the socket factory
        ConfigurableSSLSocketFactory factory = appender.getSocketFactoryPublic();

        // Assert: factory is created and correctly wired with the supplied configurations
        assertNotNull("SocketFactory should not be null", factory);
        assertSame("Factory should hold the same SSLConfiguration instance",
                sslConfig, factory.getSslConfiguration());
        assertSame("Factory should hold the same SSLParametersConfiguration instance",
                paramsConfig, factory.getSslParametersConfiguration());
    }
}
