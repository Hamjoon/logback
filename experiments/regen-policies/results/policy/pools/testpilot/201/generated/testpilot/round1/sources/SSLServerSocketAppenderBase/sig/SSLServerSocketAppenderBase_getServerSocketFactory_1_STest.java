package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import java.net.ServerSocketFactory;
import static org.junit.Assert.*;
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

    @Test
    public void testGetServerSocketFactory() {
        // Create a concrete (anonymous) subclass of the abstract base class.
        SSLServerSocketAppenderBase appender = new SSLServerSocketAppenderBase() {
            // No additional behaviour required for this test.
        };

        // Prepare minimal SSL configuration objects.
        SSLConfiguration sslConfig = new SSLConfiguration();
        SSLParametersConfiguration paramsConfig = new SSLParametersConfiguration();

        // Apply the configurations to the appender.
        appender.setSslConfiguration(sslConfig);
        appender.setSslParametersConfiguration(paramsConfig);

        // Invoke the protected method via the concrete instance.
        ServerSocketFactory factory = appender.getServerSocketFactory();

        // Verify that a factory is returned and that it is of the expected type.
        assertNotNull("The ServerSocketFactory should not be null", factory);
        assertThat("Factory should be an instance of ConfigurableSSLServerSocketFactory",
                factory, instanceOf(ConfigurableSSLServerSocketFactory.class));
    }
}
