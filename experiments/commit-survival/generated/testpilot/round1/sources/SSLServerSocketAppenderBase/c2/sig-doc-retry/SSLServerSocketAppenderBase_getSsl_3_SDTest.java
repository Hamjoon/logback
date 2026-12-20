package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SSLServerSocketAppenderBase#getSsl()}.
 */
public class SSLServerSocketAppenderBase_getSsl_3_SDTest {

    @Test
    public void testGetSsl() {
        // Create a real‑method mock of the abstract class so we can invoke the concrete getSsl()
        // implementation without having to provide a full concrete subclass.
        @SuppressWarnings("unchecked")
        SSLServerSocketAppenderBase<Object> appender =
                (SSLServerSocketAppenderBase<Object>) Mockito.mock(SSLServerSocketAppenderBase.class,
                        Mockito.CALLS_REAL_METHODS);

        // 1. When no SSL configuration has been set, getSsl() must return a non‑null default.
        SSLConfiguration defaultConfig = appender.getSsl();
        assertNotNull("Default SSL configuration should not be null", defaultConfig);
        assertThat("Default configuration should be an instance of SSLConfiguration",
                defaultConfig, instanceOf(SSLConfiguration.class));

        // 2. After a custom configuration is supplied via setSsl(...), getSsl() must return that exact instance.
        SSLConfiguration customConfig = new SSLConfiguration();
        // No need to set any specific property; we just need a distinct instance.
        appender.setSsl(customConfig);

        SSLConfiguration retrievedConfig = appender.getSsl();
        assertSame("Retrieved configuration should be the same instance that was set",
                customConfig, retrievedConfig);
    }
}
