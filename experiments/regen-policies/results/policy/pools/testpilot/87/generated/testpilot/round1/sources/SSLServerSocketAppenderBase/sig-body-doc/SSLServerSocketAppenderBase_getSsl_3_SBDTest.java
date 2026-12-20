package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_SBDTest {

    @Test
    public void testGetSsl() throws Exception {
        // Create a mock that calls real methods for the abstract class
        SSLServerSocketAppenderBase appender = Mockito.mock(
                SSLServerSocketAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Access the private 'ssl' field via reflection
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);

        // Before any call the field must be null
        assertNull("ssl field should be null before getSsl()", sslField.get(appender));

        // First call creates a default SSLConfiguration
        SSLConfiguration cfg1 = appender.getSsl();
        assertNotNull("First call to getSsl() must return a non‑null SSLConfiguration", cfg1);

        // The private field must now hold the created instance
        Object fieldValueAfterFirstCall = sslField.get(appender);
        assertSame("ssl field should reference the instance returned by getSsl()", cfg1, fieldValueAfterFirstCall);

        // Subsequent calls must return the same instance (no new objects)
        SSLConfiguration cfg2 = appender.getSsl();
        assertSame("Subsequent call to getSsl() must return the same SSLConfiguration instance", cfg1, cfg2);
    }
}
