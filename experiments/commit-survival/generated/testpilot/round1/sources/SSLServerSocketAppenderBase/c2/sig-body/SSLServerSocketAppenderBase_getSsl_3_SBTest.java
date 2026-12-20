package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the lazy‑initialisation behaviour of {@link SSLServerSocketAppenderBase#getSsl()}.
 */
public class SSLServerSocketAppenderBase_getSsl_3_SBTest {

    @Test
    public void testGetSsl() {
        // Create a mock that calls real methods for the class under test.
        // This avoids having to implement the abstract members of the base class.
        @SuppressWarnings("unchecked")
        SSLServerSocketAppenderBase<Object> appender =
                (SSLServerSocketAppenderBase<Object>) Mockito.mock(SSLServerSocketAppenderBase.class,
                        Mockito.CALLS_REAL_METHODS);

        // First call – should create a new SSLConfiguration instance.
        SSLConfiguration first = appender.getSsl();
        assertNotNull("First call to getSsl() should not return null", first);
        assertTrue("Returned object should be an instance of SSLConfiguration", first instanceof SSLConfiguration);

        // Second call – should return the same instance (lazy initialisation).
        SSLConfiguration second = appender.getSsl();
        assertSame("Subsequent calls to getSsl() should return the same instance", first, second);
    }
}
