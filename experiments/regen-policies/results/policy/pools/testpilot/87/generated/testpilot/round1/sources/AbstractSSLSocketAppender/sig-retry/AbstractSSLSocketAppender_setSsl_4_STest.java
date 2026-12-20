package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractSSLSocketAppender#setSsl(SSLConfiguration)}.
 */
public class AbstractSSLSocketAppender_setSsl_4_STest {

    /**
     * Concrete subclass of {@link AbstractSSLSocketAppender} that provides the
     * minimal abstract method implementations required for instantiation.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        /**
         * The {@code getPST()} method is defined as abstract in {@link AbstractSocketAppender}
         * (the superclass of {@link AbstractSSLSocketAppender}).  The concrete value is not
         * relevant for this test, so we simply return a dummy protocol string.
         */
        @Override
        public String getPST() {
            return "TCP";
        }
    }

    @Test
    public void testSetSsl() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);

        // Access the private/protected fields via reflection
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Field socketFactoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Field factorySslConfigField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslConfiguration");
        factorySslConfigField.setAccessible(true);

        // Act – set a non‑null SSL configuration
        appender.setSsl(mockConfig);

        // Assert – the ssl field is set
        assertEquals("ssl field should contain the supplied configuration",
                mockConfig, sslField.get(appender));

        // Assert – a ConfigurableSSLSocketFactory has been created and configured
        Object factoryObj = socketFactoryField.get(appender);
        assertNotNull("socketFactory should be instantiated", factoryObj);
        assertTrue("socketFactory should be a ConfigurableSSLSocketFactory",
                factoryObj instanceof ConfigurableSSLSocketFactory);
        ConfigurableSSLSocketFactory factory = (ConfigurableSSLSocketFactory) factoryObj;
        assertEquals("Factory must hold the same SSLConfiguration",
                mockConfig, factorySslConfigField.get(factory));

        // Act – set a null SSL configuration (reset)
        appender.setSsl(null);

        // Assert – both fields are cleared
        assertNull("ssl field should be cleared when null is passed", sslField.get(appender));
        assertNull("socketFactory should be cleared when null is passed", socketFactoryField.get(appender));
    }
}
