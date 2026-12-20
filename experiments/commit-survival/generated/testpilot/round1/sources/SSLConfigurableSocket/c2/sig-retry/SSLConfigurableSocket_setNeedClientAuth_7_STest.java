package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setNeedClientAuth(boolean)}.
 *
 * The original test tried to inspect a non‑existent {@code needClientAuth}
 * field via reflection, which caused a {@code NoSuchFieldException}.
 * The implementation of {@code SSLConfigurableSocket} does not keep an
 * internal flag – it simply forwards the call to the wrapped
 * {@link SSLSocket}.  Therefore the test now verifies only that the
 * underlying socket receives the correct calls.
 */
public class SSLConfigurableSocket_setNeedClientAuth_7_STest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // Arrange: create a mock SSLSocket and wrap it with SSLConfigurableSocket
        SSLSocket mockSslSocket = mock(SSLSocket.class);
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockSslSocket);

        // Act: enable client‑authentication
        socket.setNeedClientAuth(true);

        // Assert: the underlying SSLSocket received the call with true
        verify(mockSslSocket, times(1)).setNeedClientAuth(true);

        // Act: disable client‑authentication
        socket.setNeedClientAuth(false);

        // Assert: the underlying SSLSocket received the call with false
        verify(mockSslSocket, times(1)).setNeedClientAuth(false);
    }
}
