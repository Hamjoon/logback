package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setNeedClientAuth(boolean)}.
 */
public class SSLConfigurableSocket_setNeedClientAuth_7_STest {

    @Test
    public void testSetNeedClientAuth() {
        // Arrange: create a mock SSLSocket that the configurable wrapper will delegate to
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);

        // The SSLConfigurableSocket constructor expects a Socket; a mock SSLSocket is a Socket
        SSLConfigurableSocket configurableSocket = new SSLConfigurableSocket(mockSslSocket);

        // Act & Assert: set needClientAuth to true and verify delegation
        configurableSocket.setNeedClientAuth(true);
        Mockito.verify(mockSslSocket).setNeedClientAuth(true);

        // Act & Assert: set needClientAuth to false and verify delegation
        configurableSocket.setNeedClientAuth(false);
        Mockito.verify(mockSslSocket).setNeedClientAuth(false);

        // Ensure no other unexpected interactions occurred
        Mockito.verifyNoMoreInteractions(mockSslSocket);
    }
}
