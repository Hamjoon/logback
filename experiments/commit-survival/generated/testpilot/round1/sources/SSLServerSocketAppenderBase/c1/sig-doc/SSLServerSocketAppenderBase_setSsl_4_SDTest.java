package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_setSsl_4_SDTest {

    /**
     * Concrete subclass of the abstract {@link SSLServerSocketAppenderBase}
     * that provides no‑op implementations for the abstract methods.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {
        @Override
        protected void start() {
            // no‑op for testing
        }

        @Override
        protected void stop() {
            // no‑op for testing
        }

        @Override
        protected String getRemoteHost(java.net.Socket socket) {
            return "localhost";
        }
    }

    @Test
    public void testSetSsl() throws Exception {
        TestAppender appender = new TestAppender();

        // ---------- non‑null SSLConfiguration ----------
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockSsl);

        // Use reflection to obtain the protected serverSocketFactory field
        Field factoryField = SSLServerSocketAppenderBase.class.getDeclaredField("serverSocketFactory");
        factoryField.setAccessible(true);
        Object factoryObj = factoryField.get(appender);

        // Verify that a ConfigurableSSLServerSocketFactory was created
        assertNotNull("Factory should not be null after setting a non‑null SSLConfiguration", factoryObj);
        assertThat(factoryObj, instanceOf(ConfigurableSSLServerSocketFactory.class));

        ConfigurableSSLServerSocketFactory factory = (ConfigurableSSLServerSocketFactory) factoryObj;

        // The factory should hold the same SSLConfiguration instance we passed in
        assertThat(factory.getSsl(), sameInstance(mockSsl));

        // ---------- null SSLConfiguration ----------
        appender.setSsl(null);
        Object factoryAfterNull = factoryField.get(appender);
        assertNull("Factory should be null after setting a null SSLConfiguration", factoryAfterNull);
    }
}
