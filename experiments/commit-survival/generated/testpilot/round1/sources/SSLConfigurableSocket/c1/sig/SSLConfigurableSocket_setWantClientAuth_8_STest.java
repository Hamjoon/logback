package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

/**
 * Test for {@link SSLConfigurableSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableSocket_setWantClientAuth_8_STest {

    @Test
    public void testSetWantClientAuth() {
        // Arrange: create a mock SSLSocket and wrap it with SSLConfigurableSocket
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket configurableSocket = new SSLConfigurableSocket(mockSslSocket);

        // Act & Assert: setWantClientAuth(true) should delegate to the underlying SSLSocket
        configurableSocket.setWantClientAuth(true);
        Mockito.verify(mockSslSocket).setWantClientAuth(true);

        // Act & Assert: setWantClientAuth(false) should also delegate correctly
        configurableSocket.setWantClientAuth(false);
        Mockito.verify(mockSslSocket).setWantClientAuth(false);

        // Verify that no other interactions occurred on the mock
        Mockito.verifyNoMoreInteractions(mockSslSocket);
    }
}
