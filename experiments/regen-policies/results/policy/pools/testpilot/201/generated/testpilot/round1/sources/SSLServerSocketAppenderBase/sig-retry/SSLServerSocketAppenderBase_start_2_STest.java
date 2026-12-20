package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the {@code start()} method of {@link SSLServerSocketAppenderBase}.
 */
public class SSLServerSocketAppenderBase_start_2_STest {

    @Test
    public void testStart() {
        // Arrange – create a mock SSL configuration and an appender instance.
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);
        TestAppender appender = new TestAppender();

        // Act – inject the SSL configuration and start the appender.
        appender.setSsl(mockSsl);
        appender.start();

        // Assert – the appender must be started and must have created a
        // ConfigurableSSLServerSocketFactory that holds the same SSL configuration.
        assertTrue("Appender should be started after start()", appender.isStarted());

        ConfigurableSSLServerSocketFactory factory = appender.getFactory();
        assertNotNull("Factory must be created by start()", factory);

        SSLConfiguration sslFromFactory = getSslConfigurationFromFactory(factory);
        assertSame("Factory must contain the SSL configuration supplied to the appender",
                mockSsl, sslFromFactory);
    }

    /**
     * Helper that extracts the {@code sslConfiguration} field from a
     * {@link ConfigurableSSLServerSocketFactory} via reflection.
     */
    private static SSLConfiguration getSslConfigurationFromFactory(
            ConfigurableSSLServerSocketFactory factory) {
        try {
            java.lang.reflect.Field f = ConfigurableSSLServerSocketFactory.class
                    .getDeclaredField("sslConfiguration");
            f.setAccessible(true);
            return (SSLConfiguration) f.get(factory);
        } catch (Exception e) {
            throw new RuntimeException("Unable to read sslConfiguration from factory", e);
        }
    }

    /**
     * Concrete subclass exposing the private {@code serverSocketFactory} field
     * for verification purposes and providing the minimal abstract method
     * implementation required by {@link SSLServerSocketAppenderBase}.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {

        /** Retrieve the factory created by {@link #start()}. */
        ConfigurableSSLServerSocketFactory getFactory() {
            try {
                java.lang.reflect.Field f = SSLServerSocketAppenderBase.class
                        .getDeclaredField("serverSocketFactory");
                f.setAccessible(true);
                return (ConfigurableSSLServerSocketFactory) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException("Unable to access serverSocketFactory", e);
            }
        }

        /**
         * {@link SSLServerSocketAppenderBase} inherits an abstract method
         * {@code getPST()} from {@link AbstractServerSocketAppender}.  For the
         * purpose of this test we provide a no‑op implementation that never
         * starts a thread.
         */
        @Override
        protected ServerSocketAppenderBase.PortServerThread getPST() {
            return new ServerSocketAppenderBase.PortServerThread() {
                @Override
                public void run() {
                    // No‑op – we do not need a real server thread for this test.
                }
            };
        }
    }
}
