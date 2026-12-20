package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_setSsl_4_SDTest {

    @Test
    public void testSetSsl() throws Exception {
        // Create a minimal concrete instance of the abstract class
        SSLServerSocketAppenderBase<Object> appender = new SSLServerSocketAppenderBase<Object>() {
            @Override
            protected void start() {
                // no‑op for test
            }

            @Override
            protected void stop() {
                // no‑op for test
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op for test
            }
        };

        // Mock an SSLConfiguration
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);

        // Invoke the method under test
        appender.setSsl(mockConfig);

        // ---- Verify that the internal 'ssl' field was set correctly ----
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object sslFieldValue = sslField.get(appender);
        assertSame("The ssl field should reference the supplied configuration", mockConfig, sslFieldValue);

        // ---- Verify that a ConfigurableSSLServerSocketFactory was created ----
        Field factoryField = SSLServerSocketAppenderBase.class.getDeclaredField("serverSocketFactory");
        factoryField.setAccessible(true);
        Object factoryObj = factoryField.get(appender);
        assertNotNull("The serverSocketFactory should be instantiated", factoryObj);
        assertTrue("The serverSocketFactory should be a ConfigurableSSLServerSocketFactory",
                factoryObj instanceof ConfigurableSSLServerSocketFactory);

        // ---- Verify that the factory holds the same SSLConfiguration ----
        Field factorySslField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("ssl");
        factorySslField.setAccessible(true);
        Object factorySslValue = factorySslField.get(factoryObj);
        assertSame("The factory's SSL configuration should be the same as the one supplied",
                mockConfig, factorySslValue);
    }
}
