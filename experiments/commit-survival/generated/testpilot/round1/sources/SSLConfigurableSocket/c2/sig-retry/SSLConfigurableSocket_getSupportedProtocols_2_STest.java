package ch.qos.logback.core.net.ssl;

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

        // SSLConfigurableSocket has a constructor that accepts an SSLSocket to delegate to.
        SSLConfigurableSocket sslConfigurable = new SSLConfigurableSocket(mockedSslSocket);

        // Verify that the wrapper returns exactly the protocols supplied by the mock.
        String[] actualProtocols = sslConfigurable.getSupportedProtocols();
        assertArrayEquals(
                "Supported protocols should be delegated from the underlying SSLSocket",
                expectedProtocols,
                actualProtocols);

        // ----- Scenario 2: underlying SSLSocket returns null for supported protocols -----
        // This simulates a non‑SSL or mis‑configured socket where the delegate cannot
        // provide protocol information. The wrapper is expected to treat this as
        // “no supported protocols” and return an empty array (never null).
        SSLSocket mockedNullSslSocket = Mockito.mock(SSLSocket.class);
        Mockito.when(mockedNullSslSocket.getSupportedProtocols()).thenReturn(null);

        SSLConfigurableSocket nullConfigurable = new SSLConfigurableSocket(mockedNullSslSocket);

        String[] nullResult = nullConfigurable.getSupportedProtocols();
        assertNotNull("Result should never be null", nullResult);
        assertEquals(
                "When the underlying SSLSocket returns null, the wrapper should report zero supported protocols",
                0,
                nullResult.length);
    }
}
