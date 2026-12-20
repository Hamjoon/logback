package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_setSsl_4_SBDTest {

    @Test
    public void testSetSsl() throws Exception {
        // Create a real‑method mock of the abstract class so that the concrete
        // implementation of setSsl(SSLConfiguration) is executed.
        @SuppressWarnings("unchecked")
        AbstractSSLSocketAppender<Object> appender =
                (AbstractSSLSocketAppender<Object>) Mockito.mock(AbstractSSLSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // 1. Verify that a non‑null SSLConfiguration is stored correctly.
        SSLConfiguration sslConfig = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(sslConfig);

        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object storedValue = sslField.get(appender);
        assertSame("The ssl field should contain the instance passed to setSsl()", sslConfig, storedValue);

        // 2. Verify that passing null clears the field.
        appender.setSsl(null);
        Object clearedValue = sslField.get(appender);
        assertNull("The ssl field should be null after setSsl(null)", clearedValue);
    }
}
