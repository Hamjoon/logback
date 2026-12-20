package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.SSLSocket;
import java.io.IOException;
import java.net.InetAddress;
import java.net.Socket;

/**
 * Tests for {@link ConfigurableSSLSocketFactory#createSocket(InetAddress, int)}.
 */
public class ConfigurableSSLSocketFactory_createSocket_2_SDTest {

    @Test
    public void testCreateSocket() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the low‑level SSL objects
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLSocketFactory mockFactory = Mockito.mock(SSLSocketFactory.class);
        SSLSocket mockSocket = Mockito.mock(SSLSocket.class);

        // Define the behaviour of the mocks
        Mockito.when(mockContext.getSocketFactory()).thenReturn(mockFactory);
        InetAddress host = InetAddress.getByName("127.0.0.1");
        int port = 8443;
        Mockito.when(mockFactory.createSocket(host, port)).thenReturn(mockSocket);

        // Create the factory under test and inject the mocked SSLContext
        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory();

        // The class provides a public setter for the SSLContext; if it ever changes,
        // fall back to reflection (the test will still compile).
        try {
            factory.setSslContext(mockContext);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Use reflection as a safety‑net
            java.lang.reflect.Field ctxField = ConfigurableSSLSocketFactory.class
                    .getDeclaredField("sslContext");
            ctxField.setAccessible(true);
            ctxField.set(factory, mockContext);
        }

        // Configure additional socket options to verify they are applied
        String[] enabledProtocols = new String[] { "TLSv1.2" };
        String[] enabledCipherSuites = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        factory.setEnabledProtocols(enabledProtocols);
        factory.setEnabledCipherSuites(enabledCipherSuites);

        // Act ----------------------------------------------------------------
        Socket result = factory.createSocket(host, port);

        // Assert -------------------------------------------------------------
        // The returned socket must be the mock we prepared
        assertSame("Factory should return the socket produced by the underlying SSLSocketFactory",
                mockSocket, result);

        // Verify that the underlying factory was called with the correct arguments
        Mockito.verify(mockFactory, Mockito.times(1)).createSocket(host, port);

        // Verify that the socket options were applied
        Mockito.verify(mockSocket, Mockito.times(1)).setEnabledProtocols(enabledProtocols);
        Mockito.verify(mockSocket, Mockito.times(1)).setEnabledCipherSuites(enabledCipherSuites);
    }
}
