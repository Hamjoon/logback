package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SSLServerSocketAppenderBase#setSsl(SSLConfiguration)}.
 */
public class SSLServerSocketAppenderBase_setSsl_4_SBDTest {

    @Test
    public void testSetSsl() throws Exception {
        // Create a mock SSLConfiguration
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);

        // Create a real‑method mock of the abstract class so we can invoke the concrete setSsl method
        SSLServerSocketAppenderBase appender = Mockito.mock(SSLServerSocketAppenderBase.class,
                                                            Mockito.CALLS_REAL_METHODS);

        // Access the private 'ssl' field via reflection
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);

        // Initially the field should be null
        assertNull("SSL field should be null before setSsl is called", sslField.get(appender));

        // Set a non‑null SSL configuration and verify the field is updated
        appender.setSsl(mockSsl);
        assertSame("SSL field should contain the instance passed to setSsl", mockSsl, sslField.get(appender));

        // Set the SSL configuration to null and verify the field is cleared
        appender.setSsl(null);
        assertNull("SSL field should be null after setting null", sslField.get(appender));
    }
}
