package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledProtocols(String[])}.
 */
public class SSLConfigurableServerSocket_setEnabledProtocols_3_STest {

    @Test
    public void testSetEnabledProtocols() throws Exception {
        // Arrange: create a mock SSLServerSocket to act as the delegate.
        SSLServerSocket mockSslSocket = Mockito.mock(SSLServerSocket.class);

        // The SSLConfigurableServerSocket wraps the delegate.
        SSLConfigurableServerSocket configurableSocket = new SSLConfigurableServerSocket(mockSslSocket);

        // Define the protocols we want to enable.
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // Act: invoke the method under test.
        configurableSocket.setEnabledProtocols(expectedProtocols);

        // Assert: the internal state of the configurable socket reflects the new protocols.
        assertArrayEquals("Enabled protocols should be stored in the wrapper",
                expectedProtocols, configurableSocket.getEnabledProtocols());

        // Verify: the underlying SSLServerSocket received the same call.
        Mockito.verify(mockSslSocket).setEnabledProtocols(expectedProtocols);
    }
}
