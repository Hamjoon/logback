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
        // Create a real‑method mock of the abstract class so we can invoke the actual logic.
        @SuppressWarnings("unchecked")
        AbstractSSLSocketAppender<Object> appender =
                Mockito.mock(AbstractSSLSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // --------------------------------------------------------------------
        // 1. Set a non‑null SSLConfiguration and verify internal state.
        // --------------------------------------------------------------------
        SSLConfiguration sslConfig = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(sslConfig);

        // the getter defined in SSLComponent must return the same instance
        assertSame("SSL configuration should be stored", sslConfig, appender.getSsl());

        // use reflection to obtain the private socketFactory field
        Field sfField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object socketFactory = sfField.get(appender);

        assertNotNull("socketFactory must be created when SSL config is set", socketFactory);
        assertTrue("socketFactory must be a ConfigurableSSLSocketFactory",
                socketFactory instanceof ConfigurableSSLSocketFactory);

        ConfigurableSSLSocketFactory csf = (ConfigurableSSLSocketFactory) socketFactory;

        // ConfigurableSSLSocketFactory does not expose a public getter for the SSLConfiguration,
        // so we retrieve it via reflection.
        Field cfgField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslConfiguration");
        cfgField.setAccessible(true);
        Object factoryConfig = cfgField.get(csf);

        assertSame("Factory must contain the supplied SSL configuration",
                sslConfig, factoryConfig);

        // --------------------------------------------------------------------
        // 2. Set a null SSLConfiguration and verify that the fields are cleared.
        // --------------------------------------------------------------------
        appender.setSsl(null);

        assertNull("SSL configuration should be cleared", appender.getSsl());

        Object clearedSocketFactory = sfField.get(appender);
        assertNull("socketFactory must be cleared when SSL config is null", clearedSocketFactory);
    }
}
