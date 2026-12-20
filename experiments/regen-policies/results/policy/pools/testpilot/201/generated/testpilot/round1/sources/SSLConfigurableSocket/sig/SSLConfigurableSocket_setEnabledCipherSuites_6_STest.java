package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

/**
 * Tests for {@link SSLConfigurableSocket#setEnabledCipherSuites(String[])}.
 */
public class SSLConfigurableSocket_setEnabledCipherSuites_6_STest {

    @Test
    public void testSetEnabledCipherSuites() throws Exception {
        // Arrange: create a mock SSLSocket and wrap it with SSLConfigurableSocket
        SSLSocket mockSslSocket = Mockito.mock(SSLSocket.class);
        SSLConfigurableSocket configurableSocket = new SSLConfigurableSocket(mockSslSocket);

        // Define a sample cipher suite array
        String[] expectedSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        // Act: invoke the method under test
        configurableSocket.setEnabledCipherSuites(expectedSuites);

        // Assert: the underlying SSLSocket must receive the same array
        Mockito.verify(mockSslSocket, Mockito.times(1))
               .setEnabledCipherSuites(Mockito.eq(expectedSuites));
    }
}
