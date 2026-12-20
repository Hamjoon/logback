package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setEnabledCipherSuites(String[])}.
 */
public class SSLConfigurableSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange: create a mock SSLSocket and an SSLConfigurableSocket that wraps it.
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);

        // SSLConfigurableSocket has a constructor that accepts a Socket (the real class does).
        // We create an anonymous subclass because the class is not public‑API concrete.
        SSLConfigurableSocket configurableSocket = new SSLConfigurableSocket(mockSslSocket) {
            // No additional behaviour required for the test.
        };

        String[] expectedSuites = new String[] {
                "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        // Act: invoke the method under test.
        configurableSocket.setEnabledCipherSuites(expectedSuites);

        // Assert: the underlying SSLSocket should have received the same call.
        Mockito.verify(mockSslSocket).setEnabledCipherSuites(expectedSuites);

        // Additionally, ensure that no other interactions happened.
        Mockito.verifyNoMoreInteractions(mockSslSocket);
    }
}
