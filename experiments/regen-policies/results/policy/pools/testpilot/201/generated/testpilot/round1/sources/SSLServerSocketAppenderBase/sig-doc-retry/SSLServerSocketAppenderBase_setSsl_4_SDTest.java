package ch.qos.logback.core.net.server;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_setSsl_4_SDTest {

    /**
     * Verifies that {@link SSLServerSocketAppenderBase#setSsl(SSLConfiguration)} stores the
     * supplied {@link SSLConfiguration} in the {@code ssl} field and creates a
     * {@link ConfigurableSSLServerSocketFactory} that exposes the same configuration via
     * {@link ConfigurableSSLServerSocketFactory#getSslConfiguration()}. The test also checks that
     * passing {@code null} clears both fields.
     */
    @Test
    public void testSetSsl() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – a concrete subclass (the abstract class cannot be instantiated)
        // -----------------------------------------------------------------
        class DummyAppender extends SSLServerSocketAppenderBase<Object> {
            @Override
            protected ServerSocketFactory getServerSocketFactory() {
                // Not used in this test
                return null;
            }

            @Override
            protected Layout<Object> getPST() {
                // Not used in this test
                return null;
            }
        }

        DummyAppender appender = new DummyAppender();

        // -----------------------------------------------------------------
        // Act – set a non‑null SSLConfiguration
        // -----------------------------------------------------------------
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockSsl);

        // -----------------------------------------------------------------
        // Assert – the private fields have the expected state
        // -----------------------------------------------------------------
        // 1. The 'ssl' field must reference the same object we passed.
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object sslFieldValue = sslField.get(appender);
        assertSame("The ssl field should contain the supplied configuration", mockSsl, sslFieldValue);

        // 2. The 'socketFactory' field must be a ConfigurableSSLServerSocketFactory
        //    that returns the same SSLConfiguration via its own contract.
        Field factoryField = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        factoryField.setAccessible(true);
        Object factoryObj = factoryField.get(appender);
        assertNotNull("socketFactory should be created when a non‑null SSLConfiguration is set", factoryObj);
        assertTrue("socketFactory should be a ConfigurableSSLServerSocketFactory",
                factoryObj instanceof ConfigurableSSLServerSocketFactory);
        ConfigurableSSLServerSocketFactory factory = (ConfigurableSSLServerSocketFactory) factoryObj;
        SSLConfiguration cfgFromFactory = factory.getSslConfiguration();
        assertSame("The factory must expose the same SSLConfiguration", mockSsl, cfgFromFactory);

        // -----------------------------------------------------------------
        // Act – set a null SSLConfiguration (reset)
        // -----------------------------------------------------------------
        appender.setSsl(null);

        // -----------------------------------------------------------------
        // Assert – both fields are cleared
        // -----------------------------------------------------------------
        assertNull("ssl field should be cleared when null is supplied", sslField.get(appender));
        assertNull("socketFactory should be cleared when null is supplied", factoryField.get(appender));
    }
}
