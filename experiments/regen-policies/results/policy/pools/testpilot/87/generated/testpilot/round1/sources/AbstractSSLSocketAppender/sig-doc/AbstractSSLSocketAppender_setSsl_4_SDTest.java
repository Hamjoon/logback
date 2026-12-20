package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_setSsl_4_SDTest {

    @Test
    public void testSetSsl() throws Exception {
        // arrange – a mock SSLConfiguration
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);

        // create a real‑method mock of the abstract class (generic type can be Object)
        @SuppressWarnings("unchecked")
        AbstractSSLSocketAppender<Object> appender =
                (AbstractSSLSocketAppender<Object>) Mockito.mock(AbstractSSLSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // act – set a non‑null SSL configuration
        appender.setSsl(mockSslConfig);

        // assert – the private 'ssl' field holds the same instance
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object sslFieldValue = sslField.get(appender);
        assertSame("ssl field should reference the supplied SSLConfiguration", mockSslConfig, sslFieldValue);

        // assert – a ConfigurableSSLSocketFactory has been created and stores the same config
        Field sfField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object socketFactoryObj = sfField.get(appender);
        assertNotNull("socketFactory should be created when ssl is non‑null", socketFactoryObj);
        assertTrue("socketFactory should be an instance of ConfigurableSSLSocketFactory",
                socketFactoryObj instanceof ConfigurableSSLSocketFactory);

        // dig into the factory to verify it received the same SSLConfiguration
        Field cfgField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslConfiguration");
        cfgField.setAccessible(true);
        Object cfgFieldValue = cfgField.get(socketFactoryObj);
        assertSame("ConfigurableSSLSocketFactory must hold the supplied SSLConfiguration",
                mockSslConfig, cfgFieldValue);

        // act – set a null SSL configuration (reset)
        appender.setSsl(null);

        // assert – both fields are cleared
        assertNull("ssl field should be null after resetting with null",
                sslField.get(appender));
        assertNull("socketFactory should be null after resetting with null",
                sfField.get(appender));
    }
}
