package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#setNeedClientAuth(boolean)}.
 */
public class SSLConfigurableSocket_setNeedClientAuth_7_STest {

    @Test
    public void testSetNeedClientAuth() throws Exception {
        // Arrange: create a mock SSLSocket and wrap it with SSLConfigurableSocket
        SSLSocket mockSslSocket = mock(SSLSocket.class);
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockSslSocket);

        // Act: enable client‑authentication
        socket.setNeedClientAuth(true);

        // Assert: the underlying SSLSocket received the call
        verify(mockSslSocket, times(1)).setNeedClientAuth(true);

        // Act: disable client‑authentication
        socket.setNeedClientAuth(false);

        // Assert: the underlying SSLSocket received the call with false
        verify(mockSslSocket, times(1)).setNeedClientAuth(false);

        // Additionally verify that the internal flag was updated correctly
        Field needClientAuthField = SSLConfigurableSocket.class.getDeclaredField("needClientAuth");
        needClientAuthField.setAccessible(true);
        boolean needClientAuthValue = (Boolean) needClientAuthField.get(socket);
        assertFalse("needClientAuth flag should be false after disabling", needClientAuthValue);
    }
}
