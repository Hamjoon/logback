package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.io.IOException;

public class SSLConfigurableServerSocket_getSupportedProtocols_2_STest {

    @Test
    public void testGetSupportedProtocols() throws IOException {
        // Arrange: create a mock SSLServerSocket that returns a known protocol list
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockSslSocket.getSupportedProtocols()).thenReturn(expectedProtocols);

        // Act: create the SSLConfigurableServerSocket using the mocked SSLServerSocket
        SSLConfigurableServerSocket serverSocket = new SSLConfigurableServerSocket(mockSslSocket);

        // Act: invoke the method under test
        String[] actualProtocols = serverSocket.getSupportedProtocols();

        // Assert: the returned array matches the expected one
        assertArrayEquals(
                "Supported protocols should be delegated to the underlying SSLServerSocket",
                expectedProtocols,
                actualProtocols
        );

        // Verify that the underlying socket's method was indeed called
        Mockito.verify(mockSslSocket).getSupportedProtocols();
    }
}
