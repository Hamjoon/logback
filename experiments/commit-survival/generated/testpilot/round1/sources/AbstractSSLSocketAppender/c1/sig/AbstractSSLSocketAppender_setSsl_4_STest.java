package ch.qos.logback.core.net;

import ch.qos.logback.core.net.AbstractSSLSocketAppender;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_setSsl_4_STest {

    // Minimal concrete subclass so we can instantiate the abstract class.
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
        protected String getRemoteAddress() {
            return null;
        }
    }

    @Test
    public void testSetSsl() throws Exception {
        TestAppender appender = new TestAppender();

        // Access the (inherited) private socketFactory field via reflection.
        Field socketFactoryField = AbstractSSLSocketAppender.class
                .getSuperclass()               // AbstractSocketAppender
                .getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);

        // Initially there is no socket factory.
        assertNull("socketFactory should be null before setSsl()", socketFactoryField.get(appender));

        // -----------------------------------------------------------------
        // 1) Set a non‑null SSLConfiguration and verify a ConfigurableSSLSocketFactory
        //    is created and holds the same SSLConfiguration instance.
        // -----------------------------------------------------------------
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockSsl);

        Object socketFactory = socketFactoryField.get(appender);
        assertNotNull("socketFactory must be created after setSsl(non‑null)", socketFactory);
        assertTrue("socketFactory must be a ConfigurableSSLSocketFactory",
                socketFactory instanceof ConfigurableSSLSocketFactory);

        ConfigurableSSLSocketFactory csf = (ConfigurableSSLSocketFactory) socketFactory;

        // Verify that the ConfigurableSSLSocketFactory contains the same SSLConfiguration.
        Field sslField = ConfigurableSSLSocketFactory.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object innerSsl = sslField.get(csf);
        assertSame("ConfigurableSSLSocketFactory must hold the supplied SSLConfiguration",
                mockSsl, innerSsl);

        // -----------------------------------------------------------------
        // 2) Set a null SSLConfiguration and verify the socketFactory is cleared.
        // -----------------------------------------------------------------
        appender.setSsl(null);
        assertNull("socketFactory must be cleared after setSsl(null)", socketFactoryField.get(appender));
    }
}
