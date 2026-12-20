package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_start_2_STest {

    /**
     * Minimal concrete implementation of the abstract {@link SSLServerSocketAppenderBase}
     * required for the test.  The implementation mirrors the behaviour of the real
     * Logback class – it creates a {@link ConfigurableSSLServerSocketFactory} based on
     * the {@link SSLConfiguration} supplied via {@code setSsl(...)}.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // The protected field {@code ssl} is set by the test via {@code setSsl(...)}.
            // We simply create the concrete factory that the real implementation would
            // return.
            return new ConfigurableSSLServerSocketFactory(this.ssl);
        }
    }

    @Test
    public void testStart() throws Exception {
        // 1. Create a concrete appender instance
        TestAppender appender = new TestAppender();

        // -----------------------------------------------------------------
        // 2. Prepare a minimal SSLConfiguration and inject it into the appender
        // -----------------------------------------------------------------
        SSLConfiguration sslConfig = new SSLConfiguration();
        // No keystore/truststore configuration is required for this unit‑test – the default
        // SSLContext will be used.  The important part is that the same instance is
        // later reachable from the created ConfigurableSSLServerSocketFactory.
        appender.setSsl(sslConfig);

        // -----------------------------------------------------------------
        // 3. Ensure the appender does not try to bind to a privileged port.
        //    Setting the port to 0 lets the underlying server socket bind to an
        //    arbitrary free port (which is safe in a unit‑test environment).
        // -----------------------------------------------------------------
        Field portField = SSLServerSocketAppenderBase.class.getDeclaredField("port");
        portField.setAccessible(true);
        portField.setInt(appender, 0);

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        appender.start();

        // -----------------------------------------------------------------
        // 5. Verify that a ConfigurableSSLServerSocketFactory has been created,
        //    that it has been started and that it holds the SSLConfiguration
        //    we supplied.
        // -----------------------------------------------------------------
        // 5.1 Retrieve the private 'serverSocketFactory' field from the appender
        Field factoryField = SSLServerSocketAppenderBase.class.getDeclaredField("serverSocketFactory");
        factoryField.setAccessible(true);
        Object factoryObj = factoryField.get(appender);
        assertNotNull("serverSocketFactory should not be null after start()", factoryObj);
        assertTrue("serverSocketFactory should be a ConfigurableSSLServerSocketFactory",
                factoryObj instanceof ConfigurableSSLServerSocketFactory);
        ConfigurableSSLServerSocketFactory factory = (ConfigurableSSLServerSocketFactory) factoryObj;

        // 5.2 Verify that the factory has been started
        Field startedField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("started");
        startedField.setAccessible(true);
        boolean started = (boolean) startedField.get(factory);
        assertTrue("ConfigurableSSLServerSocketFactory should be started", started);

        // 5.3 Verify that the factory holds the same SSLConfiguration instance
        Field sslField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object sslInFactory = sslField.get(factory);
        assertSame("The SSLConfiguration set on the appender must be the one stored in the factory",
                sslConfig, sslInFactory);
    }
}
