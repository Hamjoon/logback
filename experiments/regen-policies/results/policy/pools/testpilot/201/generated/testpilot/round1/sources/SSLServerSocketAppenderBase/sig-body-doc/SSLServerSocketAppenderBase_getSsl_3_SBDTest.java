package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLServerSocketAppenderBase#getSsl()}.
 */
public class SSLServerSocketAppenderBase_getSsl_3_SBDTest {

    @Test
    public void testGetSsl() {
        // Create a mock that calls real methods for the class under test.
        SSLServerSocketAppenderBase appender = Mockito.mock(
                SSLServerSocketAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // First call – should create a default SSLConfiguration instance.
        SSLConfiguration first = appender.getSsl();
        assertNotNull("First call to getSsl() should not return null", first);
        assertEquals("Returned object should be of type SSLConfiguration",
                SSLConfiguration.class, first.getClass());

        // Second call – should return the same instance (no new object created).
        SSLConfiguration second = appender.getSsl();
        assertSame("Subsequent calls to getSsl() must return the same instance",
                first, second);
    }
}
