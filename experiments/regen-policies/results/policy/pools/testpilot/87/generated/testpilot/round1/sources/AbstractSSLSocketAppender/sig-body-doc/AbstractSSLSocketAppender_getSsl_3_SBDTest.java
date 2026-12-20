package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractSSLSocketAppender#getSsl()}.
 */
public class AbstractSSLSocketAppender_getSsl_3_SBDTest {

    /**
     * Verifies that {@code getSsl()} lazily creates a default {@link SSLConfiguration}
     * when none has been set and that it returns the same instance on subsequent calls.
     * Also checks that a manually injected configuration (via reflection) is returned
     * unchanged.
     */
    @Test
    public void testGetSsl() throws Exception {
        // Create a minimal concrete subclass of the abstract appender.
        AbstractSSLSocketAppender<Object> appender = new AbstractSSLSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }
        };

        // 1. First call – should create a default SSLConfiguration.
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("First call to getSsl() must not return null", firstCall);
        assertTrue("Returned object must be an instance of SSLConfiguration",
                firstCall instanceof SSLConfiguration);

        // 2. Second call – must return the *same* instance (no new object created).
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent calls must return the same SSLConfiguration instance",
                firstCall, secondCall);

        // 3. Inject a custom SSLConfiguration via reflection and verify it is returned.
        SSLConfiguration customConfig = new SSLConfiguration();
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        sslField.set(appender, customConfig);

        SSLConfiguration afterInjection = appender.getSsl();
        assertSame("After injecting a custom configuration, getSsl() must return it",
                customConfig, afterInjection);
    }
}
