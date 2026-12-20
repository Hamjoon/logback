package ch.qos.logback.core.net.server;

import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLServerSocketAppenderBase#getSsl()}.
 * <p>
 * The test verifies two behaviours:
 * <ul>
 *   <li>When no SSL configuration has been set, {@code getSsl()} returns a non‑null default {@link SSLConfiguration}.</li>
 *   <li>When a custom {@link SSLConfiguration} is supplied via {@code setSsl()}, the same instance is returned by {@code getSsl()}.</li>
 * </ul>
 * </p>
 */
public class SSLServerSocketAppenderBase_getSsl_3_SDTest {

    @Test
    public void testGetSsl() {
        // Create a concrete instance of the abstract SSLServerSocketAppenderBase.
        SSLServerSocketAppenderBase appender = new SSLServerSocketAppenderBase() {
            // The abstract method required by the base class is stubbed with a mock.
            @Override
            protected ConfigurableSSLServerSocketFactory getServerSocketFactory() {
                return Mockito.mock(ConfigurableSSLServerSocketFactory.class);
            }

            // Abstract method from AbstractServerSocketAppender that must be implemented.
            @Override
            protected PatternLayoutEncoder getPST() {
                // Return a mock – the actual behaviour is irrelevant for this test.
                return Mockito.mock(PatternLayoutEncoder.class);
            }
        };

        // 1. Verify the default configuration is returned when none has been set.
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultConfig);
        // The default configuration must be an instance of SSLConfiguration.
        assertTrue("Default configuration should be of type SSLConfiguration",
                defaultConfig instanceof SSLConfiguration);

        // 2. Set a custom SSLConfiguration and verify that getSsl() returns it.
        SSLConfiguration customConfig = new SSLConfiguration();

        // Apply the custom configuration via the SSLComponent contract.
        ((SSLComponent) appender).setSsl(customConfig);

        // The getter should now return the exact instance we set.
        SSLConfiguration retrievedConfig = appender.getSsl();
        assertSame("getSsl() should return the custom configuration that was set",
                customConfig, retrievedConfig);
    }
}
