package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledCipherSuites(String[])}.
 */
public class SSLConfigurableServerSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange – create a mock SSLServerSocket that will receive the delegated call
        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);

        // Pass the mock to the SSLConfigurableServerSocket constructor
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(mockDelegate);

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
