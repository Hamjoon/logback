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
        // Create a mock that calls real methods for non‑stubbed invocations.
        SSLServerSocketAppenderBase appender =
                Mockito.mock(SSLServerSocketAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // First call should create a new SSLConfiguration instance.
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("First call to getSsl() should not return null", firstCall);
        assertTrue("Returned object should be an instance of SSLConfiguration",
                firstCall instanceof SSLConfiguration);

        // Subsequent calls must return the same instance (lazy initialisation).
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent calls to getSsl() should return the same instance",
                firstCall, secondCall);
    }
}
