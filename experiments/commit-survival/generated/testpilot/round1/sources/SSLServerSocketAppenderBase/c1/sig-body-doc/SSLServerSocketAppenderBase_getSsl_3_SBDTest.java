package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_SBDTest {

    @Test
    public void testGetSsl() throws Exception {
        // Create a mock that calls real methods for concrete implementations
        SSLServerSocketAppenderBase<?> appender =
                Mockito.mock(SSLServerSocketAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // 1. When no SSL configuration has been set, getSsl() should create a default one
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("First call to getSsl() should not return null", firstCall);

        // 2. Subsequent calls should return the same instance (no new objects)
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent calls must return the same SSLConfiguration instance",
                firstCall, secondCall);

        // 3. If we manually inject a custom SSLConfiguration, getSsl() must return it
        SSLConfiguration customConfig = new SSLConfiguration();
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        sslField.set(appender, customConfig);

        SSLConfiguration afterInjection = appender.getSsl();
        assertSame("After injecting a custom SSLConfiguration, getSsl() should return it",
                customConfig, afterInjection);
    }
}
