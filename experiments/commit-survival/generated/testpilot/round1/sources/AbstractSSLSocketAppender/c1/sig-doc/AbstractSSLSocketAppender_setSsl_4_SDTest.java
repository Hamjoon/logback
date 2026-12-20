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
public class AbstractSSLSocketAppender_setSsl_4_SDTest {

    @Test
    public void testSetSsl() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a mock SSLConfiguration and a real‑method mock of the
        // abstract appender so that we can invoke the concrete setSsl method.
        // --------------------------------------------------------------------
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        @SuppressWarnings("unchecked")
        AbstractSSLSocketAppender<Object> appender =
                Mockito.mock(AbstractSSLSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // --------------------------------------------------------------------
        // Act – set a non‑null SSL configuration.
        // --------------------------------------------------------------------
        appender.setSsl(mockSslConfig);

        // --------------------------------------------------------------------
        // Assert – the private 'ssl' field must reference the supplied object.
        // --------------------------------------------------------------------
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        assertSame("ssl field should hold the supplied SSLConfiguration",
                mockSslConfig, sslField.get(appender));

        // --------------------------------------------------------------------
        // Assert – a ConfigurableSSLSocketFactory must have been created and
        // must contain the same SSLConfiguration.
        // --------------------------------------------------------------------
        Field sfField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object socketFactory = sfField.get(appender);
        assertNotNull("socketFactory should be created for non‑null SSL config", socketFactory);
        assertTrue("socketFactory should be a ConfigurableSSLSocketFactory",
                socketFactory instanceof ConfigurableSSLSocketFactory);

        Field cfgField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslConfiguration");
        cfgField.setAccessible(true);
        assertSame("ConfigurableSSLSocketFactory must hold the same SSLConfiguration",
                mockSslConfig, cfgField.get(socketFactory));

        // --------------------------------------------------------------------
        // Act – set a null SSL configuration (clearing the previous one).
        // --------------------------------------------------------------------
        appender.setSsl(null);

        // --------------------------------------------------------------------
        // Assert – both fields must now be null.
        // --------------------------------------------------------------------
        assertNull("ssl field should be cleared when null is passed", sslField.get(appender));
        assertNull("socketFactory should be cleared when null is passed", sfField.get(appender));
    }
}
