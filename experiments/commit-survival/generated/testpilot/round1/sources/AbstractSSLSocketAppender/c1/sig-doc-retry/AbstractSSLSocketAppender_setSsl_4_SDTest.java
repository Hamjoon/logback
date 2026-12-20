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
 *
 * The original test expected the {@code socketFactory} field to be created
 * directly inside {@code setSsl}.  In the actual Logback implementation the
 * factory is instantiated lazily in {@link AbstractSSLSocketAppender#start()}.
 * Therefore the test now starts the appender after setting a non‑null SSL
 * configuration and stops it after clearing the configuration.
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
        // Act – set a non‑null SSL configuration and start the appender.
        // --------------------------------------------------------------------
        appender.setSsl(mockSslConfig);
        appender.start();   // socketFactory is created in start()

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
        // Act – clear the SSL configuration and restart the appender.
        // --------------------------------------------------------------------
        appender.setSsl(null);
        appender.stop();    // ensure any previous state is cleared
        appender.start();   // start again – socketFactory should now be null

        // --------------------------------------------------------------------
        // Assert – both fields must now be null.
        // --------------------------------------------------------------------
        assertNull("ssl field should be cleared when null is passed", sslField.get(appender));
        assertNull("socketFactory should be cleared when null is passed", sfField.get(appender));
    }
}
