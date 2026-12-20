package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 * The test verifies that the factory delegates socket creation to the underlying
 * {@link SSLServerSocketFactory} and that the configured client‑auth settings are
 * applied to the created {@link SSLServerSocket}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_STest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the underlying SSLServerSocketFactory and the SSLServerSocket it creates.
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);

        // When the mock factory is asked to create a socket on any port, return the mock socket.
        Mockito.when(mockFactory.createServerSocket(Mockito.anyInt())).thenReturn(mockSocket);

        // Prepare a real SSLParametersConfiguration that requests client authentication.
        SSLParametersConfiguration sslParametersConfiguration = new SSLParametersConfiguration();
        sslParametersConfiguration.setNeedClientAuth(true);   // <-- the setting we want to verify

        // Create the ConfigurableSSLServerSocketFactory under test, injecting the mock factory
        // and the configuration instance.
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(sslParametersConfiguration, mockFactory);

        // ----- act -----------------------------------------------------------
        int testPort = 0; // 0 lets the OS pick an available port; the value is irrelevant for the mock.
        SSLServerSocket createdSocket = (SSLServerSocket) factory.createServerSocket(testPort);

        // ----- assert ---------------------------------------------------------
        // Verify that the underlying factory was invoked with the correct port.
        Mockito.verify(mockFactory, Mockito.times(1)).createServerSocket(testPort);

        // Verify that the socket returned by the factory is exactly the mock we supplied.
        assertSame("The socket returned by createServerSocket should be the mock socket",
                mockSocket, createdSocket);

        // Verify that the factory applied the client‑auth configuration to the socket.
        Mockito.verify(mockSocket, Mockito.times(1)).setNeedClientAuth(true);
    }
}
