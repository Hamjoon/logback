package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class AbstractSSLSocketAppender_start_2_SDTest {

    /**
     * Concrete implementation of {@link AbstractSSLSocketAppender} that
     * supplies a harmless {@link OutputStream} so that the {@code start()}
     * method can be exercised without opening a real socket.
     */
    private static class TestAppender extends SSLSocketAppender {

        @Override
        protected OutputStream createOutputStream() throws IOException {
            // Return a dummy stream – we never actually write to it in this test.
            return new ByteArrayOutputStream();
        }

        /** Expose the protected {@code socketFactory} for verification. */
        ConfigurableSSLSocketFactory getSocketFactory() {
            return this.socketFactory;
        }
    }

    @Test
    public void testStart() {
        // ----- arrange -------------------------------------------------------
        // Mock an SSLConfiguration that returns a mock ConfigurableSSLSocketFactory.
        SSLConfiguration mockSslConfig = Mockito.mock(SSLConfiguration.class);
        ConfigurableSSLSocketFactory mockFactory = Mockito.mock(ConfigurableSSLSocketFactory.class);
        Mockito.when(mockSslConfig.getSslSocketFactory()).thenReturn(mockFactory);

        // Create the concrete appender and configure it.
        TestAppender appender = new TestAppender();
        appender.setRemoteHost("localhost");
        appender.setPort(12345);
        appender.setSslConfiguration(mockSslConfig);

        // ----- act -----------------------------------------------------------
        appender.start();

        // ----- assert ---------------------------------------------------------
        // The appender should be marked as started.
        assertTrue("Appender should be started after start()", appender.isStarted());

        // The socketFactory field must be the one supplied by the mocked SSLConfiguration.
        assertSame("SocketFactory should be the one returned by SSLConfiguration",
                mockFactory, appender.getSocketFactory());

        // Verify that the SSLConfiguration was actually consulted.
        Mockito.verify(mockSslConfig).getSslSocketFactory();
    }
}
