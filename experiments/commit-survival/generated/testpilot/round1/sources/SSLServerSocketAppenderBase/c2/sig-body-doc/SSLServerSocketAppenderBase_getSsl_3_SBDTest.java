package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import static org.junit.Assert.*;

public class SSLServerSocketAppenderBase_getSsl_3_SBDTest {

    /**
     * Verifies the behaviour of {@link SSLServerSocketAppenderBase#getSsl()}:
     * <ul>
     *   <li>When no SSL configuration has been set, a default {@link SSLConfiguration}
     *       instance is created and returned.</li>
     *   <li>Subsequent calls return the same instance (no new objects are created).</li>
     *   <li>When a custom configuration is supplied via {@code setSsl}, that same
     *       instance is returned.</li>
     * </ul>
     */
    @Test
    public void testGetSsl() {
        // --------------------------------------------------------------------
        // 1. Create a minimal concrete subclass of the abstract base class.
        // --------------------------------------------------------------------
        class TestAppender extends SSLServerSocketAppenderBase<Object> {
            @Override
            protected ConfigurableSSLServerSocketFactory getServerSocketFactory() {
                // Not needed for this test – return null.
                return null;
            }

            @Override
            public void start() {
                // No‑op for the test.
            }

            @Override
            public void stop() {
                // No‑op for the test.
            }
        }

        SSLServerSocketAppenderBase<Object> appender = new TestAppender();

        // --------------------------------------------------------------------
        // 2. Default configuration – should be created lazily.
        // --------------------------------------------------------------------
        SSLConfiguration firstCall = appender.getSsl();
        assertNotNull("The default SSLConfiguration must not be null", firstCall);
        assertEquals("The default configuration should be of type SSLConfiguration",
                SSLConfiguration.class, firstCall.getClass());

        // --------------------------------------------------------------------
        // 3. Subsequent call – must return the same instance (no new object).
        // --------------------------------------------------------------------
        SSLConfiguration secondCall = appender.getSsl();
        assertSame("Subsequent getSsl() calls must return the same instance",
                firstCall, secondCall);

        // --------------------------------------------------------------------
        // 4. Set a custom configuration and verify that getSsl() returns it.
        // --------------------------------------------------------------------
        SSLConfiguration customConfig = new SSLConfiguration();
        customConfig.setKeyStore("customKeystore");
        appender.setSsl(customConfig);

        SSLConfiguration afterSet = appender.getSsl();
        assertSame("After setting a custom SSLConfiguration, getSsl() must return that instance",
                customConfig, afterSet);
    }
}
