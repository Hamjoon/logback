package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.Socket;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests the {@link SSLConfigurableSocket#setEnabledProtocols(String[])} method.
 * The method should simply forward the call to the underlying delegate socket.
 */
public class SSLConfigurableSocket_setEnabledProtocols_3_SBTest {

    @Test
    public void testSetEnabledProtocols() throws Exception {
        // Arrange – create a mock delegate socket
        Socket mockDelegate = Mockito.mock(Socket.class);

        // Try to instantiate SSLConfigurableSocket with a constructor that accepts a delegate.
        // If such a constructor does not exist, fall back to reflection to inject the mock.
        SSLConfigurableSocket sslSocket;
        try {
            Constructor<SSLConfigurableSocket> ctor = SSLConfigurableSocket.class
                    .getDeclaredConstructor(Socket.class);
            ctor.setAccessible(true);
            sslSocket = ctor.newInstance(mockDelegate);
        } catch (NoSuchMethodException nsme) {
            // No suitable constructor – use the default constructor and set the private field.
            sslSocket = new SSLConfigurableSocket();
            Field delegateField = SSLConfigurableSocket.class.getDeclaredField("delegate");
            delegateField.setAccessible(true);
            delegateField.set(sslSocket, mockDelegate);
        }

        // Act – call the method under test with a non‑empty array
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        sslSocket.setEnabledProtocols(protocols);

        // Assert – the delegate must have received the exact same array
        Mockito.verify(mockDelegate, Mockito.times(1))
                .setEnabledProtocols(Mockito.eq(protocols));

        // Act – call the method again with an empty array to cover another edge case
        String[] empty = new String[0];
        sslSocket.setEnabledProtocols(empty);

        // Assert – the delegate must have been called with the empty array as well
        Mockito.verify(mockDelegate, Mockito.times(1))
                .setEnabledProtocols(Mockito.eq(empty));
    }
}
