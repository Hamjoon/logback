package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

public class SSLConfigurableSocket_setEnabledCipherSuites_6_SBTest {

    @Test
    public void testSetEnabledCipherSuites() {
        // Arrange: create a mock SSLSocket and wrap it with SSLConfigurableSocket
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);

        // Define a sample cipher suite array
        String[] expectedSuites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };

        // Act: invoke the method under test
        socket.setEnabledCipherSuites(expectedSuites);

        // Assert: verify that the delegate received the exact same array
        Mockito.verify(mockDelegate).setEnabledCipherSuites(expectedSuites);
    }
}
