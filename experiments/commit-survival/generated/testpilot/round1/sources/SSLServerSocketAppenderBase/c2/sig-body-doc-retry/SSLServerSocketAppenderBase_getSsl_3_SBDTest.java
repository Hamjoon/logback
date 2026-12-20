package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.KeyStoreFactoryBean;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.server.SSLServerSocketAppender;
import org.junit.Test;

import static org.junit.Assert.*;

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
public class SSLServerSocketAppenderBase_getSsl_3_SBDTest {

    @Test
    public void testGetSsl() {
        // --------------------------------------------------------------------
        // 1. Use the concrete SSLServerSocketAppender provided by Logback.
        //    It already implements all abstract methods of the base class.
        // --------------------------------------------------------------------
        SSLServerSocketAppenderBase<?> appender = new SSLServerSocketAppender();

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

        // The setKeyStore method expects a KeyStoreFactoryBean, not a plain String.
        KeyStoreFactoryBean ksFactory = new KeyStoreFactoryBean();
        ksFactory.setResource("customKeystore"); // the actual value is irrelevant for the test
        customConfig.setKeyStore(ksFactory);

        appender.setSsl(customConfig);

        SSLConfiguration afterSet = appender.getSsl();
        assertSame("After setting a custom SSLConfiguration, getSsl() must return that instance",
                customConfig, afterSet);
    }
}
