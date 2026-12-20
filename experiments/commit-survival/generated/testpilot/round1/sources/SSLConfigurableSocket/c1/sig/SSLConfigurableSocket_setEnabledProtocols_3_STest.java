package ch.qos.logback.core.net.ssl;

// ch.qos.logback.core.net.ssl.SSLConfigurableSocket
// public void setEnabledProtocols(String[] protocols)

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#setEnabledProtocols(String[])}.
 * The test verifies that the supplied protocol array is stored internally
 * and, when the underlying socket is an {@link SSLSocket}, that the call
 * is delegated to the socket.
 */
public class SSLConfigurableSocket_setEnabledProtocols_3_STest {

    @Test
    public void testSetEnabledProtocols() throws Exception {
        // --- arrange ---------------------------------------------------------
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };

        // mock an SSLSocket – the delegate that should receive the call
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);

        // create the object under test using the no‑arg constructor
        SSLConfigurableSocket socket = new SSLConfigurableSocket();

        // inject the mock socket into the private 'socket' field
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(socket, mockSslSocket);

        // --- act -------------------------------------------------------------
        socket.setEnabledProtocols(expectedProtocols);

        // --- assert ----------------------------------------------------------
        // 1. the internal field 'enabledProtocols' must contain the supplied array
        Field protocolsField = SSLConfigurableSocket.class.getDeclaredField("enabledProtocols");
        protocolsField.setAccessible(true);
        String[] actualStored = (String[]) protocolsField.get(socket);
        assertArrayEquals("The enabledProtocols field should be set to the supplied array",
                expectedProtocols, actualStored);

        // 2. the underlying SSLSocket must have received the same array
        Mockito.verify(mockSslSocket).setEnabledProtocols(expectedProtocols);
    }
}
