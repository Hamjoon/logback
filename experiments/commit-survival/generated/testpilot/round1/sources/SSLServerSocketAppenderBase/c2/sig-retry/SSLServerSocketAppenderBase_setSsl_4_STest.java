package ch.qos.logback.core.net.server;

import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_setSsl_4_STest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * that satisfies the abstract contract of {@link AbstractServerSocketAppender}.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op – we only need the object for reflection tests
        }

        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        /**
         * The abstract {@code getPST()} method from {@link AbstractServerSocketAppender}
         * is not used by the test, so we simply return {@code null}.
         */
        @Override
        protected PatternLayoutEncoder getPST() {
            return null;
        }
    }

    @Test
    public void testSetSsl() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a concrete instance of the abstract SSLServerSocketAppenderBase
        // -----------------------------------------------------------------
        SSLServerSocketAppenderBase<Object> appender = new TestAppender();

        // -----------------------------------------------------------------
        // 2. Verify the initial state (no SSL configuration, no socket factory)
        // -----------------------------------------------------------------
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        assertNull("SSL configuration should be null before setSsl()", sslField.get(appender));

        Field factoryField = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        factoryField.setAccessible(true);
        assertNull("Socket factory should be null before setSsl()", factoryField.get(appender));

        // -----------------------------------------------------------------
        // 3. Set a mock SSLConfiguration and verify that internal fields are updated
        // -----------------------------------------------------------------
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockSslConfig);

        // the ssl field must now hold the mock instance
        assertSame("SSL configuration should be the one we set", mockSslConfig, sslField.get(appender));

        // a ConfigurableSSLServerSocketFactory must have been created
        Object factoryObj = factoryField.get(appender);
        assertNotNull("Socket factory must be created when SSL config is supplied", factoryObj);
        assertTrue("Socket factory must be of type ConfigurableSSLServerSocketFactory",
                factoryObj instanceof ConfigurableSSLServerSocketFactory);

        // the factory should retain the same SSLConfiguration (checked via reflection)
        Field factorySslField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("ssl");
        factorySslField.setAccessible(true);
        Object factorySsl = factorySslField.get(factoryObj);
        assertSame("Factory must contain the same SSLConfiguration we supplied", mockSslConfig, factorySsl);

        // -----------------------------------------------------------------
        // 4. Reset the SSL configuration to null and verify that fields are cleared
        // -----------------------------------------------------------------
        appender.setSsl(null);

        assertNull("SSL configuration should be cleared after setting null", sslField.get(appender));
        assertNull("Socket factory should be cleared after setting null", factoryField.get(appender));
    }
}
