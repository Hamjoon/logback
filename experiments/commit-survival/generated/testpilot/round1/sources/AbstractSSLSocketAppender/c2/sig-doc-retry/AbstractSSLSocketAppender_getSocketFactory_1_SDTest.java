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
     * that exposes the protected {@code getSocketFactory()} method for testing
     * and provides the required abstract members.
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

        /**
         * AbstractSocketAppender defines an abstract {@code getPST()} method.
         * For the purpose of this test a {@code null} implementation is sufficient.
         */
        @Override
        protected java.io.OutputStream getPST() {
            return null;
        }

        /** Expose the protected method as public for the test. */
        public ConfigurableSSLSocketFactory getSocketFactoryPublic() {
            return (ConfigurableSSLSocketFactory) super.getSocketFactory();
        }

        /** Public wrapper to set the SSL configuration (the original setter is protected). */
        public void setSslConfigurationPublic(SSLConfiguration cfg) {
            super.setSslConfiguration(cfg);
        }

        /** Public wrapper to set the SSL parameters configuration (the original setter is protected). */
        public void setSslParametersConfigurationPublic(SSLParametersConfiguration cfg) {
            super.setSslParametersConfiguration(cfg);
        }
    }

    @Test
    public void testGetSocketFactory() {
        // Arrange: create appender and configure SSL settings
        TestAppender appender = new TestAppender();

        SSLConfiguration sslConfig = new SSLConfiguration();          // default configuration
        SSLParametersConfiguration paramsConfig = new SSLParametersConfiguration(); // default parameters

        // Use the public wrappers to inject the configurations
        appender.setSslConfigurationPublic(sslConfig);
        appender.setSslParametersConfigurationPublic(paramsConfig);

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
