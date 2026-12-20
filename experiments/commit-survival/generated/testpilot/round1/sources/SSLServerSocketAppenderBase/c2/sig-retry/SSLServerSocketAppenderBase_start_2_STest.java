package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Fixed test for {@link SSLServerSocketAppenderBase#start()}.
 *
 * <p>The original test failed because:
 * <ul>
 *   <li>{@link SSLServerSocketAppenderBase} requires implementation of the abstract
 *       {@code getPST()} method.</li>
 *   <li>The {@code SSLConfiguration} class in the version under test does not expose a
 *       {@code validate()} method nor a public {@code setSslConfiguration(...)} setter.</li>
 *   <li>Consequently the test tried to call non‑existent methods.</li>
 * </ul>
 *
 * <p>This version:
 * <ol>
 *   <li>Provides a minimal concrete {@code TestAppender} that implements {@code getPST()}
 *       (returning {@code null} because it is not used in the {@code start()} flow).</li>
 *   <li>Injects a mocked {@link SSLConfiguration} into the appender via reflection.</li>
 *   <li>Removes the call to the non‑existent {@code validate()} method and its verification.</li>
 *   <li>Leaves the rest of the assertions unchanged, confirming that the
 *       {@link ConfigurableSSLServerSocketFactory} is created and holds the supplied
 *       {@link SSLConfiguration} instance.</li>
 * </ol>
 */
public class SSLServerSocketAppenderBase_start_2_STest {

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * that returns a mocked {@link ServerSocket}. The abstract {@code getPST()}
     * method is implemented with a dummy return value because it is not needed
     * for the {@code start()} logic under test.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // Return a mock so no real network activity occurs.
            return mock(ServerSocket.class);
        }

        @Override
        protected Object getPST() {
            // The pattern layout encoder (or similar) is not required for this test.
            return null;
        }
    }

    @Test
    public void testStart() throws Exception {
        // --------------------------------------------------------------------
        // Arrange
        // --------------------------------------------------------------------
        // Mock SSLConfiguration – we only need an instance, no behaviour.
        SSLConfiguration mockConfig = mock(SSLConfiguration.class);

        // Create the concrete test appender.
        TestAppender appender = new TestAppender();

        // Inject the mocked SSLConfiguration via reflection (no public setter exists).
        Field cfgField = SSLServerSocketAppenderBase.class.getDeclaredField("sslConfiguration");
        cfgField.setAccessible(true);
        cfgField.set(appender, mockConfig);

        // Use an arbitrary (non‑negative) port; the socket creation is mocked.
        appender.setPort(0);

        // --------------------------------------------------------------------
        // Act
        // --------------------------------------------------------------------
        appender.start();

        // --------------------------------------------------------------------
        // Assert
        // --------------------------------------------------------------------
        // 1. The appender must be marked as started.
        assertTrue("Appender should be started", appender.isStarted());

        // 2. A ConfigurableSSLServerSocketFactory must have been created.
        Field factoryField = SSLServerSocketAppenderBase.class
                .getDeclaredField("serverSocketFactory");
        factoryField.setAccessible(true);
        Object factoryObj = factoryField.get(appender);
        assertNotNull("serverSocketFactory should not be null", factoryObj);
        assertTrue("Factory should be a ConfigurableSSLServerSocketFactory",
                factoryObj instanceof ConfigurableSSLServerSocketFactory);

        // 3. The factory must hold the same SSLConfiguration instance we supplied.
        Field cfgInFactoryField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("sslConfiguration");
        cfgInFactoryField.setAccessible(true);
        Object cfgInFactory = cfgInFactoryField.get(factoryObj);
        assertSame("Factory must contain the injected SSLConfiguration",
                mockConfig, cfgInFactory);
    }
}
