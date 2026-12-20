package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.net.Socket;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#getSupportedProtocols()}.
 */
public class SSLConfigurableSocket_getSupportedProtocols_2_STest {

    @Test
    public void testGetSupportedProtocols() {
        // ----- Scenario 1: underlying socket is an SSLSocket -----
        SSLSocket mockedSslSocket = Mockito.mock(SSLSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockedSslSocket.getSupportedProtocols()).thenReturn(expectedProtocols);

        // SSLConfigurableSocket has a constructor that accepts a Socket to delegate to.
        SSLConfigurableSocket sslConfigurable = new SSLConfigurableSocket(mockedSslSocket);

        // Verify that the wrapper returns exactly the protocols supplied by the mock.
        String[] actualProtocols = sslConfigurable.getSupportedProtocols();
        assertArrayEquals("Supported protocols should be delegated from the underlying SSLSocket",
                expectedProtocols, actualProtocols);

        // ----- Scenario 2: underlying socket is NOT an SSLSocket -----
        Socket plainSocket = Mockito.mock(Socket.class);
        SSLConfigurableSocket plainConfigurable = new SSLConfigurableSocket(plainSocket);

        // For a non‑SSL socket the implementation is expected to return an empty array.
        String[] plainResult = plainConfigurable.getSupportedProtocols();
        assertNotNull("Result should never be null", plainResult);
        assertEquals("Non‑SSL sockets should report zero supported protocols", 0, plainResult.length);
    }
}
