package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link AbstractSSLSocketAppender#setSsl(SSLConfiguration)}.
 */
public class AbstractSSLSocketAppender_setSsl_4_STest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {
        @Override
        protected String getRemoteHost() {
            return "localhost";
        }

        @Override
        protected int getPort() {
            return 0;
        }

        @Override
        protected java.io.OutputStream getOutputStream() {
            return new java.io.ByteArrayOutputStream();
        }
    }

    @Test
    public void testSetSsl() throws Exception {
        TestAppender appender = new TestAppender();

        // ---------- non‑null SSLConfiguration ----------
        SSLConfiguration cfg = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(cfg);

        // Verify the protected 'ssl' field was set
        java.lang.reflect.Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        assertSame("ssl field should reference the supplied configuration", cfg, sslField.get(appender));

        // Verify a ConfigurableSSLSocketFactory was created and holds the same config
        java.lang.reflect.Field factoryField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        factoryField.setAccessible(true);
        Object factory = factoryField.get(appender);
        assertNotNull("socketFactory should be instantiated for non‑null SSLConfiguration", factory);
        assertTrue("socketFactory should be an instance of ConfigurableSSLSocketFactory",
                factory instanceof ConfigurableSSLSocketFactory);

        java.lang.reflect.Field factorySslField = ConfigurableSSLSocketFactory.class.getDeclaredField("ssl");
        factorySslField.setAccessible(true);
        assertSame("ConfigurableSSLSocketFactory must contain the same SSLConfiguration",
                cfg, factorySslField.get(factory));

        // ---------- null SSLConfiguration ----------
        appender.setSsl(null);

        // The 'ssl' field should now be null
        assertNull("ssl field should be null after setting null configuration", sslField.get(appender));
        // The socketFactory should also be cleared
        assertNull("socketFactory should be null after setting null configuration", factoryField.get(appender));
    }
}
