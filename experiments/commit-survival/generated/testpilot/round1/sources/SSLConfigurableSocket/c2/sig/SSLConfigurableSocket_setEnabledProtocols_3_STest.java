package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setEnabledProtocols(String[])}.
 */
public class SSLConfigurableSocket_setEnabledProtocols_3_STest {

    @Test
    public void testSetEnabledProtocols() {
        // Arrange: create a mock SSLSocket and wrap it with SSLConfigurableSocket
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket configurableSocket = new SSLConfigurableSocket(mockSslSocket);

        // Define the protocols we expect to be set
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // Act: invoke the method under test
        configurableSocket.setEnabledProtocols(expectedProtocols);

        // Assert: verify that the underlying SSLSocket received the same call
        Mockito.verify(mockSslSocket).setEnabledProtocols(expectedProtocols);
    }
}
