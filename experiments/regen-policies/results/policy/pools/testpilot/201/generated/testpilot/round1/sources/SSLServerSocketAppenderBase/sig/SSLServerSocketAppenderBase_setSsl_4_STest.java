package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.net.ServerSocketFactory;

/**
 * Tests for {@link SSLServerSocketAppenderBase#setSsl(SSLConfiguration)}.
 */
public class SSLServerSocketAppenderBase_setSsl_4_STest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * exposing the protected fields for verification.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // The base class uses the protected field {@code socketFactory}.
            return this.socketFactory;
        }

        // The base class is abstract; we provide no‑op lifecycle methods.
        @Override
        public void start() { /* no‑op */ }

        @Override
        public void stop() { /* no‑op */ }

        // Helper accessors for the test.
        SSLConfiguration getSslConfig() {
            return this.ssl;
        }

        ConfigurableSSLServerSocketFactory getSocketFactoryInstance() {
            return this.socketFactory;
        }
    }

    @Test
    public void testSetSsl() {
        // Arrange
        TestAppender appender = new TestAppender();

        // Initially both fields must be null.
        assertNull("SSL configuration should be null before setSsl()", appender.getSslConfig());
        assertNull("Socket factory should be null before setSsl()", appender.getSocketFactoryInstance());

        // Act – set a non‑null SSLConfiguration.
        SSLConfiguration mockConfig = Mockito.mock(SSLConfiguration.class);
        appender.setSsl(mockConfig);

        // Assert – the ssl field is stored unchanged.
        assertSame("SSL configuration should be stored as‑is", mockConfig, appender.getSslConfig());

        // Assert – a ConfigurableSSLServerSocketFactory is created.
        ConfigurableSSLServerSocketFactory factory = appender.getSocketFactoryInstance();
        assertNotNull("Socket factory must be created when SSL config is non‑null", factory);
        assertThat(factory, Matchers.instanceOf(ConfigurableSSLServerSocketFactory.class));

        // The factory should hold the same SSLConfiguration instance.
        // ConfigurableSSLServerSocketFactory does not expose the configuration publicly,
        // so we use reflection to verify the internal field.
        try {
            java.lang.reflect.Field cfgField = ConfigurableSSLServerSocketFactory.class
                    .getDeclaredField("sslConfiguration");
            cfgField.setAccessible(true);
            Object internalCfg = cfgField.get(factory);
            assertSame("Factory must contain the supplied SSLConfiguration", mockConfig, internalCfg);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the internal field name changes, fail the test – this is a contract check.
            fail("Unable to verify internal SSLConfiguration of ConfigurableSSLServerSocketFactory: " + e);
        }

        // Act – set null to clear the configuration.
        appender.setSsl(null);

        // Assert – both fields are cleared.
        assertNull("SSL configuration should be cleared after setSsl(null)", appender.getSslConfig());
        assertNull("Socket factory should be cleared after setSsl(null)", appender.getSocketFactoryInstance());
    }
}
