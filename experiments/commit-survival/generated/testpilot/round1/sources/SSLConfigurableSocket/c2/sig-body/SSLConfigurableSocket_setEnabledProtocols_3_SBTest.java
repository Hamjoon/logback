package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;

import static org.junit.Assert.*;

public class SSLConfigurableSocket_setEnabledProtocols_3_SBTest {

    @Test
    public void testSetEnabledProtocols() {
        // Arrange: create a mock SSLSocket and the wrapper under test
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);

        // Act: invoke the method with a sample protocol array
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        socket.setEnabledProtocols(protocols);

        // Assert: verify that the delegate received the exact same array
        Mockito.verify(mockDelegate).setEnabledProtocols(protocols);
    }
}
