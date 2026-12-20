package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import java.lang.reflect.Field;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledCipherSuites(String[])}.
 */
public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange – create a real SSLConfigurableServerSocket bound to an arbitrary free port
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(0);

        // Create a mock SSLServerSocket that will receive the delegated call
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // Replace the internal delegate with our mock via reflection
        Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("serverSocket");
        delegateField.setAccessible(true);
        delegateField.set(socket, mockDelegate);

        // Act – set a non‑null array of cipher suites
        String[] suites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        socket.setEnabledCipherSuites(suites);

        // Assert – the mock delegate should have received the exact call
        Mockito.verify(mockDelegate, Mockito.times(1)).setEnabledCipherSuites(suites);

        // Act – call with null (should be a no‑op and must not throw)
        socket.setEnabledCipherSuites(null);

        // Assert – no additional interaction with the mock for a null argument
        Mockito.verifyNoMoreInteractions(mockDelegate);
    }
}
