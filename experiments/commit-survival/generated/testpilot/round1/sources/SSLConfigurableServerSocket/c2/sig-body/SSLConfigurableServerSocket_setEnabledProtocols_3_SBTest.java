package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledProtocols(String[])}.
 */
public class SSLConfigurableServerSocket_setEnabledProtocols_3_SBTest {

    @Test
    public void testSetEnabledProtocols() throws Exception {
        // Arrange: create a mock SSLServerSocket and the wrapper under test
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // Act: invoke the method under test
        socket.setEnabledProtocols(expectedProtocols);

        // Assert: verify that the delegate received the exact same array
        Mockito.verify(mockDelegate, Mockito.times(1)).setEnabledProtocols(expectedProtocols);
    }
}
