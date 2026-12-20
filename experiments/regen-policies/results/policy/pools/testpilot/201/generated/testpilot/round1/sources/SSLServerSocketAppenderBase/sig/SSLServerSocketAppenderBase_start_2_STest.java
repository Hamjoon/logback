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
        assertSame("Factory must contain the SSL configuration supplied to the appender",
                mockSsl, factory.getSslConfiguration());
    }

    /**
     * Concrete subclass exposing the protected {@code serverSocketFactory} field
     * for verification purposes.
     */
    private static class TestAppender extends SSLServerSocketAppenderBase<Object> {
        ConfigurableSSLServerSocketFactory getFactory() {
            return this.serverSocketFactory;
        }
    }
}
