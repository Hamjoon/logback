package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setWantClientAuth(boolean)}.
 */
public class SSLConfigurableSocket_setWantClientAuth_8_STest {

    @Test
    public void testSetWantClientAuth() {
        // Arrange: create a mock SSLSocket and wrap it with SSLConfigurableSocket
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket configurableSocket = new SSLConfigurableSocket(mockSslSocket);

        // Act & Assert: true value
        configurableSocket.setWantClientAuth(true);
        Mockito.verify(mockSslSocket).setWantClientAuth(true);

        // Act & Assert: false value
        configurableSocket.setWantClientAuth(false);
        Mockito.verify(mockSslSocket).setWantClientAuth(false);

        // Verify no other interactions occurred on the mock
        Mockito.verifyNoMoreInteractions(mockSslSocket);
    }
}
