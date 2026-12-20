package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class SSLConfigurableSocket_setEnabledCipherSuites_6_SBTest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange: create a mock delegate and inject it into a fresh SSLConfigurableSocket instance
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);

        // SSLConfigurableSocket does not expose a public constructor that accepts a delegate,
        // so we instantiate it via reflection and set the private 'delegate' field.
        Constructor<SSLConfigurableSocket> ctor = SSLConfigurableSocket.class
                .getDeclaredConstructor();
        ctor.setAccessible(true);
        SSLConfigurableSocket socket = ctor.newInstance();

        Field delegateField = SSLConfigurableSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(socket, mockDelegate);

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
