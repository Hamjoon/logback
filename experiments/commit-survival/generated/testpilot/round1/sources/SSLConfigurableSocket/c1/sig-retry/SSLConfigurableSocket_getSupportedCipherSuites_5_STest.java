package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests for {@link SSLConfigurableSocket#getSupportedCipherSuites()}.
 */
public class SSLConfigurableSocket_getSupportedCipherSuites_5_STest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Arrange – create a mock SSLSocket that returns a known cipher suite list
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        String[] expectedSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"
        };
        Mockito.when(mockSslSocket.getSupportedCipherSuites()).thenReturn(expectedSuites);

        // --------------------------------------------------------------------
        // The original test tried to use a no‑arg constructor that does not exist.
        // SSLConfigurableSocket only provides a protected constructor that takes a
        // java.net.Socket (or a subclass) as its argument.  We obtain that
        // constructor via reflection, make it accessible and invoke it with a
        // null argument – the actual socket instance will be replaced later
        // with our mock.
        // --------------------------------------------------------------------
        Constructor<SSLConfigurableSocket> ctor = SSLConfigurableSocket.class
                .getDeclaredConstructor(Socket.class);
        ctor.setAccessible(true);
        SSLConfigurableSocket socketUnderTest = ctor.newInstance((Socket) null);

        // Inject the mock SSLSocket into the private field named "socket"
        Field socketField = SSLConfigurableSocket.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(socketUnderTest, mockSslSocket);

        // Act – call the method under test
        String[] actualSuites = socketUnderTest.getSupportedCipherSuites();

        // Assert – the returned array should be exactly the one supplied by the mock
        assertArrayEquals(
                "The supported cipher suites should match the mock's return value",
                expectedSuites,
                actualSuites
        );
    }
}
