package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

public class SSLServerSocketAppenderBase_setSsl_4_SBTest {

    @Test
    public void testSetSsl() throws Exception {
        // Create a mock SSLConfiguration
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);

        // Create a mock of the abstract class that calls real methods
        SSLServerSocketAppenderBase appender = Mockito.mock(
                SSLServerSocketAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Invoke the method under test
        appender.setSsl(mockSslConfig);

        // Use reflection to read the private 'ssl' field
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object fieldValue = sslField.get(appender);

        // Verify that the field was set to the exact instance we passed
        assertSame("The ssl field should contain the instance passed to setSsl()", mockSslConfig, fieldValue);
    }
}
