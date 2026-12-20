package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SSLServerSocketAppenderBase#getSsl()}.
 */
public class SSLServerSocketAppenderBase_getSsl_3_SDTest {

    @Test
    public void testGetSsl() {
        // Create a mock that calls real methods for concrete implementations.
        @SuppressWarnings("unchecked")
        SSLServerSocketAppenderBase<Object> appender =
                Mockito.mock(SSLServerSocketAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. When no SSL configuration has been set, getSsl() must return a non‑null default.
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultConfig);

        // 2. The default configuration should be cached – repeated calls return the same instance.
        assertSame("Subsequent calls should return the same default SSL configuration",
                defaultConfig, appender.getSsl());

        // 3. After explicitly setting an SSL configuration, getSsl() must return that instance.
        SSLConfiguration customConfig = new SSLConfiguration();
        appender.setSsl(customConfig);
        assertSame("After setting, getSsl() should return the custom configuration",
                customConfig, appender.getSsl());
    }
}
