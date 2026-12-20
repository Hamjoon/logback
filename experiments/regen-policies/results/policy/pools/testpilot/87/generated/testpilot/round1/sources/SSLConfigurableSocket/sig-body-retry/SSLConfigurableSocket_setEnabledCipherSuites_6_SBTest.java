package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.mockito.Mockito;

import javax.net.ssl.SSLSocket;
import java.lang.reflect.Constructor;

public class SSLConfigurableSocket_setEnabledCipherSuites_6_SBTest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange: create a mock delegate
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);

        // SSLConfigurableSocket has a constructor that accepts the delegate SSLSocket.
        Constructor<SSLConfigurableSocket> ctor = SSLConfigurableSocket.class
                .getDeclaredConstructor(SSLSocket.class);
        ctor.setAccessible(true);
        SSLConfigurableSocket socket = ctor.newInstance(mockDelegate);

        // Define a sample cipher suite array
        String[] suites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        // Act: invoke the method under test
        socket.setEnabledCipherSuites(suites);

        // Assert: verify that the delegate received the exact same array
        Mockito.verify(mockDelegate, Mockito.times(1)).setEnabledCipherSuites(suites);
    }
}
