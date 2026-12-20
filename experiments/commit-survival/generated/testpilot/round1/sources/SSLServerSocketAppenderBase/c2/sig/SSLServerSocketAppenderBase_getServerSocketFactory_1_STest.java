package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SSLServerSocketAppenderBase#getServerSocketFactory()}.
 */
public class SSLServerSocketAppenderBase_getServerSocketFactory_1_STest {

    @Test
    public void testGetServerSocketFactory() throws Exception {
        // Create a concrete instance of the abstract base class.
        SSLServerSocketAppenderBase appender = new SSLServerSocketAppenderBase() {};

        // 1. When no SSL configuration is supplied the factory must be null.
        assertNull("Factory should be null when SSL configuration is not set",
                appender.getServerSocketFactory());

        // 2. After supplying an SSLConfiguration the method must return a
        //    ConfigurableSSLServerSocketFactory that wraps the same configuration.
        SSLConfiguration sslConfig = new SSLConfiguration(); // default (empty) config is sufficient
        appender.setSslConfiguration(sslConfig);

        Object factory = appender.getServerSocketFactory();
        assertNotNull("Factory should not be null after SSL configuration is set", factory);
        assertThat("Factory should be an instance of ConfigurableSSLServerSocketFactory",
                factory, Matchers.instanceOf(ConfigurableSSLServerSocketFactory.class));

        ConfigurableSSLServerSocketFactory csf = (ConfigurableSSLServerSocketFactory) factory;

        // Verify that the factory holds the exact SSLConfiguration we supplied.
        java.lang.reflect.Field cfgField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("sslConfiguration");
        cfgField.setAccessible(true);
        SSLConfiguration innerConfig = (SSLConfiguration) cfgField.get(csf);
        assertSame("The factory must contain the SSLConfiguration that was set on the appender",
                sslConfig, innerConfig);
    }
}
