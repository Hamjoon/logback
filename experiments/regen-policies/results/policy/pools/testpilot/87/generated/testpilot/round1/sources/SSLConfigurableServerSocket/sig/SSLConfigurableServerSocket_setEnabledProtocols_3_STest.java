package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledProtocols(String[])}.
 * The test verifies that the call is correctly delegated to the underlying
 * {@link SSLServerSocket}.
 */
public class SSLConfigurableServerSocket_setEnabledProtocols_3_STest {

    @Test
    public void testSetEnabledProtocols() throws Exception {
        // Arrange: create a mock SSLServerSocket and wrap it
        SSLServerSocket mockSslServerSocket = Mockito.mock(SSLServerSocket.class);
        SSLConfigurableServerSocket wrapper = new SSLConfigurableServerSocket(mockSslServerSocket);

        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // Act: invoke the method under test
        wrapper.setEnabledProtocols(expectedProtocols);

        // Assert: verify that the underlying SSLServerSocket received the same call
        Mockito.verify(mockSslServerSocket, Mockito.times(1))
               .setEnabledProtocols(Mockito.eq(expectedProtocols));
    }
}
