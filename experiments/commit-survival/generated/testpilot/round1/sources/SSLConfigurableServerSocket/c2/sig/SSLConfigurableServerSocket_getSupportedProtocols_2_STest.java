package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;

public class SSLConfigurableServerSocket_getSupportedProtocols_2_STest {

    @Test
    public void testGetSupportedProtocols() throws IOException {
        // Arrange: create a mock SSLServerSocket that returns a known protocol list
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockSslSocket.getSupportedProtocols()).thenReturn(expectedProtocols);

        // Arrange: mock the factory to return the mock socket
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        Mockito.when(mockFactory.createServerSocket(
                Mockito.anyInt(),
                Mockito.anyInt(),
                Mockito.<InetAddress>any()))
                .thenReturn(mockSslSocket);

        // Act: create the SSLConfigurableServerSocket using the mocked factory
        SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(
                0,          // port (0 = any free port)
                0,          // backlog
                null,       // bind address
                mockFactory // our mocked factory
        );

        // Act: invoke the method under test
        String[] actualProtocols = serverSocket.getSupportedProtocols();

        // Assert: the returned array matches the expected one
        assertArrayEquals("Supported protocols should be delegated to the underlying SSLServerSocket",
                expectedProtocols, actualProtocols);

        // Verify that the underlying socket's method was indeed called
        Mockito.verify(mockSslSocket).getSupportedProtocols();
    }
}
