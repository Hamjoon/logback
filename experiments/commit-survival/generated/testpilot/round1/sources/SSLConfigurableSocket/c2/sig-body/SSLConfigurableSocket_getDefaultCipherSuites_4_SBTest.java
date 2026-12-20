package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;

public class SSLConfigurableSocket_getDefaultCipherSuites_4_SBTest {

    @Test
    public void testGetDefaultCipherSuites() {
        // Arrange: mock the delegate SSLSocket to return a known cipher suite list
        String[] expectedCipherSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };
        SSLSocket mockDelegate = Mockito.mock(SSLSocket.class);
        Mockito.when(mockDelegate.getEnabledCipherSuites()).thenReturn(expectedCipherSuites);

        // Act: create the SSLConfigurableSocket with the mocked delegate and invoke the method
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);
        String[] actualCipherSuites = socket.getDefaultCipherSuites();

        // Assert: the method should return exactly what the delegate provides
        assertArrayEquals(
                "Returned cipher suites should match the delegate's enabled cipher suites",
                expectedCipherSuites,
                actualCipherSuites
        );
    }
}
