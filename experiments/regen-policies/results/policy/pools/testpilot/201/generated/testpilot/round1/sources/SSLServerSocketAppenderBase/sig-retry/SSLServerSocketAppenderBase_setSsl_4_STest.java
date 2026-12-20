package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ServerSocketFactory;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLServerSocketAppenderBase#setSsl(SSLConfiguration)}.
 */
public class SSLServerSocketAppenderBase_setSsl_4_STest {

    /**
     * Helper methods to read the private {@code ssl} and {@code socketFactory}
     * fields of {@link SSLServerSocketAppenderBase} via reflection.
     */
    private static SSLConfiguration getSslField(SSLServerSocketAppenderBase<?> appender) {
        try {
            Field f = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
            f.setAccessible(true);
            return (SSLConfiguration) f.get(appender);
        } catch (Exception e) {
            throw new AssertionError("Unable to read private field 'ssl'", e);
        }
    }

    private static ConfigurableSSLServerSocketFactory getSocketFactoryField(SSLServerSocketAppenderBase<?> appender) {
        try {
            Field f = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
            f.setAccessible(true);
            return (ConfigurableSSLServerSocketFactory) f.get(appender);
        } catch (Exception e) {
            throw new AssertionError("Unable to read private field 'socketFactory'", e);
        }
    }

    @Test
    public void testSetSsl() {
        // Use the concrete implementation provided by Logback.
        SSLServerSocketAppender<Object> appender = new SSLServerSocketAppender<>();

        // Initially both fields must be null.
        assertNull("SSL configuration should be null before setSsl()", getSslField(appender));
        assertNull("Socket factory should be null before setSsl()", getSocketFactoryField(appender));

        // Act – set a non‑null SSLConfiguration.
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockConfig);

        // The ssl field must store the supplied instance unchanged.
        assertSame("SSL configuration should be stored as‑is", mockConfig, getSslField(appender));

        // A ConfigurableSSLServerSocketFactory must be created.
        ConfigurableSSLServerSocketFactory factory = getSocketFactoryField(appender);
        assertNotNull("Socket factory must be created when SSL config is non‑null", factory);
        assertThat(factory, Matchers.instanceOf(ConfigurableSSLServerSocketFactory.class));

        // Verify that the factory holds the same SSLConfiguration instance.
        try {
            Field cfgField = ConfigurableSSLServerSocketFactory.class
                    .getDeclaredField("sslConfiguration");
            cfgField.setAccessible(true);
            Object internalCfg = cfgField.get(factory);
            assertSame("Factory must contain the supplied SSLConfiguration", mockConfig, internalCfg);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify internal SSLConfiguration of ConfigurableSSLServerSocketFactory: " + e);
        }

        // Act – set null to clear the configuration.
        appender.setSsl(null);

        // Both fields must be cleared.
        assertNull("SSL configuration should be cleared after setSsl(null)", getSslField(appender));
        assertNull("Socket factory should be cleared after setSsl(null)", getSocketFactoryField(appender));
    }
}
