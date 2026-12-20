package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.net.InetAddress;

/**
 * Test for {@link SSLConfigurableServerSocket#getSupportedCipherSuites()}.
 */
public class SSLConfigurableServerSocket_getSupportedCipherSuites_5_SBTest {

    @Test
    public void testGetSupportedCipherSuites() throws Exception {
        // Arrange: create a mock delegate that returns a known cipher suite array.
        String[] expectedCipherSuites = new String[] {
                "TLS_RSA_WITH_AES_128_CBC_SHA",
                "TLS_RSA_WITH_AES_256_CBC_SHA"
        };

        SSLServerSocket mockDelegate = Mockito.mock(SSLServerSocket.class);
        Mockito.when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedCipherSuites);

        // Mock the factory so that the SSLConfigurableServerSocket uses our mock delegate.
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        Mockito.when(mockFactory.createServerSocket(Mockito.anyInt(),
                                                    Mockito.anyInt(),
                                                    Mockito.isNull(InetAddress.class)))
               .thenReturn(mockDelegate);

        // Act: instantiate the socket with the mocked factory and invoke the method under test.
        SSLConfigurableServerSocket socket =
                new SSLConfigurableServerSocket(0, 0, null, mockFactory);

        String[] actualCipherSuites = socket.getSupportedCipherSuites();

        // Assert: the returned array matches the stubbed value and the delegate method was called.
        assertArrayEquals("The cipher suites returned should match the delegate's value",
                          expectedCipherSuites, actualCipherSuites);
        Mockito.verify(mockDelegate).getSupportedCipherSuites();
    }
}
