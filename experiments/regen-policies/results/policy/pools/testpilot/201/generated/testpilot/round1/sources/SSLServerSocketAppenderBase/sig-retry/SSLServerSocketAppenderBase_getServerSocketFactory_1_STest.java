package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import javax.net.ServerSocketFactory;

import static org.junit.Assert.assertNotNull;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests the protected {@code getServerSocketFactory()} method of
 * {@link SSLServerSocketAppenderBase}. The test creates a concrete instance of the
 * abstract base class, supplies a minimal {@link SSLConfiguration} and
 * {@link SSLParametersConfiguration}, and verifies that the returned
 * {@link ServerSocketFactory} is a non‑null {@link ConfigurableSSLServerSocketFactory}.
 */
public class SSLServerSocketAppenderBase_getServerSocketFactory_1_STest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}.
     * Only the abstract {@code getPST()} method is implemented (returning {@code null})
     * because it is not needed for this test.  Helper methods expose the protected
     * configuration setters and the {@code getServerSocketFactory()} method.
     */
    private static class ConcreteSSLServerSocketAppender extends SSLServerSocketAppenderBase {

        /** Required abstract method – not used in this test. */
        @Override
        protected String getPST() {
            return null;
        }

        /** Expose the protected setter for the SSL configuration. */
        public void setSslConfigurationPublic(SSLConfiguration cfg) {
            setSslConfiguration(cfg);
        }

        /** Expose the protected setter for the SSL parameters configuration. */
        public void setSslParametersConfigurationPublic(SSLParametersConfiguration cfg) {
            setSslParametersConfiguration(cfg);
        }

        /** Expose the protected {@code getServerSocketFactory()} method. */
        public ServerSocketFactory getServerSocketFactoryPublic() {
            return getServerSocketFactory();
        }
    }

    @Test
    public void testGetServerSocketFactory() {
        // Create a concrete instance of the abstract base class.
        ConcreteSSLServerSocketAppender appender = new ConcreteSSLServerSocketAppender();

        // Prepare minimal SSL configuration objects.
        SSLConfiguration sslConfig = new SSLConfiguration();
        SSLParametersConfiguration paramsConfig = new SSLParametersConfiguration();

        // Apply the configurations to the appender via the public wrappers.
        appender.setSslConfigurationPublic(sslConfig);
        appender.setSslParametersConfigurationPublic(paramsConfig);

        // Invoke the protected method via the public wrapper.
        ServerSocketFactory factory = appender.getServerSocketFactoryPublic();

        // Verify that a factory is returned and that it is of the expected type.
        assertNotNull("The ServerSocketFactory should not be null", factory);
        assertThat("Factory should be an instance of ConfigurableSSLServerSocketFactory",
                factory, instanceOf(ConfigurableSSLServerSocketFactory.class));
    }
}
