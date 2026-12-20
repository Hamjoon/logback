package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;

public class SSLConfigurableSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // ----- arrange -----
        // a mock socket that will receive the delegated call
        Socket mockSocket = Mockito.mock(Socket.class);

        // SSLConfigurableSocket has a constructor that accepts the underlying socket
        SSLConfigurableSocket sslSocket = new SSLConfigurableSocket(mockSocket);

        String[] suites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };

        // ----- act (non‑null array) -----
        sslSocket.setEnabledCipherSuites(suites);

        // ----- assert internal state -----
        Field field = SSLConfigurableSocket.class.getDeclaredField("enabledCipherSuites");
        field.setAccessible(true);
        assertArrayEquals("The internal enabledCipherSuites field must match the supplied array",
                suites, (String[]) field.get(sslSocket));

        // ----- verify delegation to the underlying socket -----
        Mockito.verify(mockSocket, Mockito.times(1)).setEnabledCipherSuites(suites);

        // ----- act (null array) -----
        Mockito.reset(mockSocket);               // clear previous interactions
        sslSocket.setEnabledCipherSuites(null);

        // ----- assert internal state cleared -----
        assertNull("The internal enabledCipherSuites field must be null after a null assignment",
                field.get(sslSocket));

        // ----- verify no delegation when null is supplied -----
        Mockito.verifyNoInteractions(mockSocket);
    }
}
