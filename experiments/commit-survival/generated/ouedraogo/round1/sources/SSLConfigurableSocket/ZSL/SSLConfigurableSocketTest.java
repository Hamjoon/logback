package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLParameters;

/**
 * Unit tests for {@link SSLConfigurableSocket}.
 *
 * The tests use a Mockito‑mocked {@link SSLSocket} to verify that
 * {@link SSLConfigurableSocket} correctly forwards calls to the underlying
 * delegate and that hostname verification logic manipulates {@link SSLParameters}
 * as expected.
 */
public class SSLConfigurableSocketTest {

    private SSLSocket mockSocket;
    private SSLConfigurableSocket sslConfigurableSocket;

    @Before
    public void setUp() {
        mockSocket = Mockito.mock(SSLSocket.class);
        sslConfigurableSocket = new SSLConfigurableSocket(mockSocket);
    }

    @After
    public void tearDown() {
        mockSocket = null;
        sslConfigurableSocket = null;
    }

    @Test
    public void getDefaultProtocols_ShouldReturnDelegateEnabledProtocols() {
        String[] expected = new String[] { "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockSocket.getEnabledProtocols()).thenReturn(expected);

        String[] actual = sslConfigurableSocket.getDefaultProtocols();

        assertArrayEquals("Default protocols should match delegate's enabled protocols",
                expected, actual);
        Mockito.verify(mockSocket).getEnabledProtocols();
    }

    @Test
    public void getSupportedProtocols_ShouldReturnDelegateSupportedProtocols() {
        String[] expected = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3" };
        Mockito.when(mockSocket.getSupportedProtocols()).thenReturn(expected);

        String[] actual = sslConfigurableSocket.getSupportedProtocols();

        assertArrayEquals(expected, actual);
        Mockito.verify(mockSocket).getSupportedProtocols();
    }

    @Test
    public void setEnabledProtocols_ShouldDelegateCall() {
        String[] protocols = new String[] { "TLSv1.3" };
        sslConfigurableSocket.setEnabledProtocols(protocols);

        Mockito.verify(mockSocket).setEnabledProtocols(protocols);
    }

    @Test
    public void getDefaultCipherSuites_ShouldReturnDelegateEnabledCipherSuites() {
        String[] expected = new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        Mockito.when(mockSocket.getEnabledCipherSuites()).thenReturn(expected);

        String[] actual = sslConfigurableSocket.getDefaultCipherSuites();

        assertArrayEquals(expected, actual);
        Mockito.verify(mockSocket).getEnabledCipherSuites();
    }

    @Test
    public void getSupportedCipherSuites_ShouldReturnDelegateSupportedCipherSuites() {
        String[] expected = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        Mockito.when(mockSocket.getSupportedCipherSuites()).thenReturn(expected);

        String[] actual = sslConfigurableSocket.getSupportedCipherSuites();

        assertArrayEquals(expected, actual);
        Mockito.verify(mockSocket).getSupportedCipherSuites();
    }

    @Test
    public void setEnabledCipherSuites_ShouldDelegateCall() {
        String[] suites = new String[] { "TLS_RSA_WITH_AES_128_GCM_SHA256" };
        sslConfigurableSocket.setEnabledCipherSuites(suites);

        Mockito.verify(mockSocket).setEnabledCipherSuites(suites);
    }

    @Test
    public void setNeedClientAuth_ShouldDelegateCall() {
        sslConfigurableSocket.setNeedClientAuth(true);
        Mockito.verify(mockSocket).setNeedClientAuth(true);

        sslConfigurableSocket.setNeedClientAuth(false);
        Mockito.verify(mockSocket).setNeedClientAuth(false);
    }

    @Test
    public void setWantClientAuth_ShouldDelegateCall() {
        sslConfigurableSocket.setWantClientAuth(true);
        Mockito.verify(mockSocket).setWantClientAuth(true);

        sslConfigurableSocket.setWantClientAuth(false);
        Mockito.verify(mockSocket).setWantClientAuth(false);
    }

    @Test
    public void setHostnameVerification_False_ShouldDoNothing() {
        // When hostname verification is disabled, the method must return early.
        sslConfigurableSocket.setHostnameVerification(false);

        // Verify that no interaction with SSLParameters occurred.
        Mockito.verify(mockSocket, Mockito.never()).getSSLParameters();
        Mockito.verify(mockSocket, Mockito.never()).setSSLParameters(Mockito.any(SSLParameters.class));
    }

    @Test
    public void setHostnameVerification_True_ShouldEnableHTTPSAlgorithm() {
        // Prepare a real SSLParameters instance that we can inspect after the call.
        SSLParameters originalParams = new SSLParameters();
        // Ensure the algorithm is initially null to prove the method sets it.
        assertNull("Pre‑condition: endpoint identification algorithm should be null",
                originalParams.getEndpointIdentificationAlgorithm());

        Mockito.when(mockSocket.getSSLParameters()).thenReturn(originalParams);

        sslConfigurableSocket.setHostnameVerification(true);

        // Verify that the socket was asked for its SSLParameters.
        Mockito.verify(mockSocket).getSSLParameters();

        // Verify that the same SSLParameters instance was passed back to the socket.
        Mockito.verify(mockSocket).setSSLParameters(originalParams);

        // Finally, assert that the algorithm was set to "HTTPS".
        assertThat("Endpoint identification algorithm must be set to HTTPS",
                originalParams.getEndpointIdentificationAlgorithm(), is("HTTPS"));
    }
}
