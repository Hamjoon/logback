package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_setSsl_4_SDTest {

    @Test
    public void testSetSsl() throws Exception {
        // Create a minimal concrete instance of the abstract base class.
        // The only abstract method we have to implement is getPST(); we return null
        // because the test does not depend on its behaviour.
        SSLServerSocketAppenderBase<Object> appender = new SSLServerSocketAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected AbstractServerSocketAppender.ServerThread getPST() {
                // The test does not need a real server thread, so we simply return null.
                return null;
            }
        };

        // ---------- Test setting a non‑null SSLConfiguration ----------
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockConfig);

        // Verify the private 'ssl' field now holds the supplied configuration
        java.lang.reflect.Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        assertSame("ssl field should reference the supplied configuration", mockConfig, sslField.get(appender));

        // Verify the private 'sslServerSocketFactory' field is created and holds the same config
        java.lang.reflect.Field factoryField = SSLServerSocketAppenderBase.class.getDeclaredField("sslServerSocketFactory");
        factoryField.setAccessible(true);
        Object factoryObj = factoryField.get(appender);
        assertNotNull("sslServerSocketFactory should be instantiated when ssl is non‑null", factoryObj);
        assertTrue("sslServerSocketFactory should be of type ConfigurableSSLServerSocketFactory",
                factoryObj instanceof ConfigurableSSLServerSocketFactory);

        // Dive into the factory to ensure it kept the original SSLConfiguration
        java.lang.reflect.Field cfgField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("sslConfiguration");
        cfgField.setAccessible(true);
        assertSame("Factory should retain the same SSLConfiguration instance",
                mockConfig, cfgField.get(factoryObj));

        // ---------- Test resetting with a null SSLConfiguration ----------
        appender.setSsl(null);

        // Both fields should now be null
        assertNull("ssl field should be null after resetting with null", sslField.get(appender));
        assertNull("sslServerSocketFactory should be null after resetting with null", factoryField.get(appender));
    }
}
