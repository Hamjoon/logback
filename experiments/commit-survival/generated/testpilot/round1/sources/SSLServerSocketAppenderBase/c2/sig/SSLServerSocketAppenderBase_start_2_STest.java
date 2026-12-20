package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SSLServerSocketAppenderBase_start_2_STest {

    /**
     * A minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * that returns a mocked {@link ServerSocket}. This prevents the superclass
     * from trying to bind a real socket during the test.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {
        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // Return a mock so no real network activity occurs.
            return mock(ServerSocket.class);
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock SSLConfiguration and make its validate() method a no‑op.
        SSLConfiguration mockConfig = mock(SSLConfiguration.class);
        doNothing().when(mockConfig).validate();

        // Create the concrete test appender and inject the mock configuration.
        TestAppender appender = new TestAppender();
        appender.setSslConfiguration(mockConfig);
        // Use an arbitrary (non‑negative) port; the socket creation is mocked.
        appender.setPort(0);

        // Act ----------------------------------------------------------------
        appender.start();

        // Assert -------------------------------------------------------------
        // 1. The SSLConfiguration.validate() method must have been invoked.
        verify(mockConfig, times(1)).validate();

        // 2. The appender must be marked as started.
        assertTrue("Appender should be started", appender.isStarted());

        // 3. A ConfigurableSSLServerSocketFactory must have been created.
        Field factoryField = SSLServerSocketAppenderBase.class
                .getDeclaredField("serverSocketFactory");
        factoryField.setAccessible(true);
        Object factoryObj = factoryField.get(appender);
        assertNotNull("serverSocketFactory should not be null", factoryObj);
        assertTrue("Factory should be a ConfigurableSSLServerSocketFactory",
                factoryObj instanceof ConfigurableSSLServerSocketFactory);

        // 4. The factory must hold the same SSLConfiguration instance we supplied.
        Field cfgField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("sslConfiguration");
        cfgField.setAccessible(true);
        Object cfgInFactory = cfgField.get(factoryObj);
        assertSame("Factory must contain the injected SSLConfiguration",
                mockConfig, cfgInFactory);
    }
}
