package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableSocket#setEnabledProtocols(String[])}.
 */
public class SSLConfigurableSocket_setEnabledProtocols_3_STest {

    @Test
    public void testSetEnabledProtocols() throws Exception {
        // Arrange: create a mock SSLSocket and inject it into a fresh SSLConfigurableSocket instance.
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket socket = new SSLConfigurableSocket();

        // The underlying socket field is private; use reflection to replace it with our mock.
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(socket, mockSslSocket);

        // Act: call the method under test with a sample protocol array.
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        socket.setEnabledProtocols(expectedProtocols);

        // Assert: the mock SSLSocket must have received the same array.
        Mockito.verify(mockSslSocket).setEnabledProtocols(expectedProtocols);

        // Additionally, verify that the SSLConfigurableSocket stored the array internally.
        Field enabledProtocolsField = SSLConfigurableSocket.class.getDeclaredField("enabledProtocols");
        enabledProtocolsField.setAccessible(true);
        String[] actualStored = (String[]) enabledProtocolsField.get(socket);
        assertArrayEquals("The enabled protocols should be stored inside the socket",
                expectedProtocols, actualStored);
    }
}
