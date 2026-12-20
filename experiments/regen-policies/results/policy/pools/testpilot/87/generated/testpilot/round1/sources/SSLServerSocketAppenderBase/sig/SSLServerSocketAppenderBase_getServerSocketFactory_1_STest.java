package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import java.lang.reflect.Method;
import java.net.ServerSocketFactory;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

public class SSLServerSocketAppenderBase_getServerSocketFactory_1_STest {

    @Test
    public void testGetServerSocketFactory() throws Exception {
        // Create a concrete instance of the abstract base class
        SSLServerSocketAppenderBase<Object> appender = new SSLServerSocketAppenderBase<Object>() {};

        // Access the protected method via reflection
        Method getFactoryMethod = SSLServerSocketAppenderBase.class
                .getDeclaredMethod("getServerSocketFactory");
        getFactoryMethod.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. When no SSL configuration is supplied, the default factory is used
        // -----------------------------------------------------------------
        ServerSocketFactory defaultFactory = (ServerSocketFactory) getFactoryMethod.invoke(appender);
        assertNotNull("Default factory should not be null", defaultFactory);
        assertSame("Should return the JVM default ServerSocketFactory",
                ServerSocketFactory.getDefault(), defaultFactory);

        // -----------------------------------------------------------------
        // 2. When an SSLConfiguration is set, a ConfigurableSSLServerSocketFactory is returned
        // -----------------------------------------------------------------
        SSLConfiguration sslConfig = new SSLConfiguration(); // minimal, non‑null config
        appender.setSsl(sslConfig);                       // SSLComponent method

        ServerSocketFactory sslFactory = (ServerSocketFactory) getFactoryMethod.invoke(appender);
        assertNotNull("SSL factory should not be null", sslFactory);
        assertThat("Factory should be a ConfigurableSSLServerSocketFactory",
                sslFactory, instanceOf(ConfigurableSSLServerSocketFactory.class));

        // Verify that the created factory holds the same SSLConfiguration instance
        ConfigurableSSLServerSocketFactory configurableFactory =
                (ConfigurableSSLServerSocketFactory) sslFactory;
        assertSame("The SSLConfiguration inside the factory must be the one we set",
                sslConfig, configurableFactory.getSsl());
    }
}
