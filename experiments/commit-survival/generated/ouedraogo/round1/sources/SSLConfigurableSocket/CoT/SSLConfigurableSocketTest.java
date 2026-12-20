package ch.qos.logback.core.net.ssl;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link SSLConfigurableSocket}.
 *
 * The tests verify that every public method correctly delegates to the underlying
 * {@link SSLSocket} and also cover relevant edge‑cases such as {@code null}
 * arguments, empty arrays and the behaviour of {@code setHostnameVerification}.
 */
@RunWith(MockitoJUnitRunner.class)
public class SSLConfigurableSocketTest {

    /** The mocked SSLSocket that will receive all delegated calls. */
    @Mock
    private SSLSocket mockSocket;

    /** Instance under test. */
    private SSLConfigurableSocket sslConfigurableSocket;

    @Before
    public void setUp() {
        // Initialise the wrapper with the mocked delegate.
        sslConfigurableSocket = new SSLConfigurableSocket(mockSocket);
    }

    /* ---------------------------------------------------------------------- */
    /*  Public method signatures (extracted from the source)                */
    /* ---------------------------------------------------------------------- */
    // public SSLConfigurableSocket(SSLSocket delegate)
    // public String[] getDefaultProtocols()
    // public String[] getSupportedProtocols()
    // public void setEnabledProtocols(String[] protocols)
    // public String[] getDefaultCipherSuites()
    // public String[] getSupportedCipherSuites()
    // public void setEnabledCipherSuites(String[] suites)
    // public void setNeedClientAuth(boolean state)
    // public void setWantClientAuth(boolean state)
    // public void setHostnameVerification(boolean hostnameVerification)

    /* ---------------------------------------------------------------------- */
    /*  Basic delegation tests                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getDefaultProtocols_delegatesToSocket() {
        String[] expected = {"TLSv1.2", "TLSv1.3"};
        when(mockSocket.getEnabledProtocols()).thenReturn(expected);

        String[] actual = sslConfigurableSocket.getDefaultProtocols();

        assertArrayEquals("Should return the delegate's enabled protocols", expected, actual);
        verify(mockSocket).getEnabledProtocols();
    }

    @Test
    public void getSupportedProtocols_delegatesToSocket() {
        String[] expected = {"TLSv1", "TLSv1.1", "TLSv1.2"};
        when(mockSocket.getSupportedProtocols()).thenReturn(expected);

        String[] actual = sslConfigurableSocket.getSupportedProtocols();

        assertArrayEquals("Should return the delegate's supported protocols", expected, actual);
        verify(mockSocket).getSupportedProtocols();
    }

    @Test
    public void setEnabledProtocols_delegatesToSocket() {
        String[] protocols = {"TLSv1.3"};
        sslConfigurableSocket.setEnabledProtocols(protocols);
        verify(mockSocket).setEnabledProtocols(protocols);
    }

    @Test
    public void getDefaultCipherSuites_delegatesToSocket() {
        String[] expected = {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        when(mockSocket.getEnabledCipherSuites()).thenReturn(expected);

        String[] actual = sslConfigurableSocket.getDefaultCipherSuites();

        assertArrayEquals(expected, actual);
        verify(mockSocket).getEnabledCipherSuites();
    }

    @Test
    public void getSupportedCipherSuites_delegatesToSocket() {
        String[] expected = {"TLS_RSA_WITH_AES_256_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384"};
        when(mockSocket.getSupportedCipherSuites()).thenReturn(expected);

        String[] actual = sslConfigurableSocket.getSupportedCipherSuites();

        assertArrayEquals(expected, actual);
        verify(mockSocket).getSupportedCipherSuites();
    }

    @Test
    public void setEnabledCipherSuites_delegatesToSocket() {
        String[] suites = {"TLS_RSA_WITH_AES_128_GCM_SHA256", "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256"};
        sslConfigurableSocket.setEnabledCipherSuites(suites);
        verify(mockSocket).setEnabledCipherSuites(suites);
    }

    @Test
    public void setNeedClientAuth_delegatesToSocket() {
        sslConfigurableSocket.setNeedClientAuth(true);
        verify(mockSocket).setNeedClientAuth(true);
    }

    @Test
    public void setWantClientAuth_delegatesToSocket() {
        sslConfigurableSocket.setWantClientAuth(false);
        verify(mockSocket).setWantClientAuth(false);
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case and exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void setEnabledProtocols_nullArray_throws() {
        // Configure the mock to throw NPE when a null array is passed.
        doThrow(new NullPointerException("protocols is null"))
                .when(mockSocket).setEnabledProtocols(null);

        sslConfigurableSocket.setEnabledProtocols(null);
    }

    @Test
    public void setEnabledProtocols_emptyArray_isAccepted() {
        String[] empty = new String[0];
        sslConfigurableSocket.setEnabledProtocols(empty);
        verify(mockSocket).setEnabledProtocols(empty);
    }

    @Test(expected = NullPointerException.class)
    public void setEnabledCipherSuites_nullArray_throws() {
        doThrow(new NullPointerException("cipher suites is null"))
                .when(mockSocket).setEnabledCipherSuites(null);

        sslConfigurableSocket.setEnabledCipherSuites(null);
    }

    @Test
    public void setEnabledCipherSuites_emptyArray_isAccepted() {
        String[] empty = new String[0];
        sslConfigurableSocket.setEnabledCipherSuites(empty);
        verify(mockSocket).setEnabledCipherSuites(empty);
    }

    /* ---------------------------------------------------------------------- */
    /*  Hostname verification specific tests                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void setHostnameVerification_true_configuresEndpointIdentification() {
        // Prepare a mutable SSLParameters instance.
        SSLParameters originalParams = new SSLParameters();
        when(mockSocket.getSSLParameters()).thenReturn(originalParams);

        sslConfigurableSocket.setHostnameVerification(true);

        // Capture the SSLParameters passed to setSSLParameters.
        ArgumentCaptor<SSLParameters> captor = ArgumentCaptor.forClass(SSLParameters.class);
        verify(mockSocket).setSSLParameters(captor.capture());

        SSLParameters usedParams = captor.getValue();
        assertThat("Endpoint identification algorithm must be set to HTTPS",
                usedParams.getEndpointIdentificationAlgorithm(), is("HTTPS"));
    }

    @Test
    public void setHostnameVerification_false_doesNotTouchSSLParameters() {
        // No interaction with getSSLParameters or setSSLParameters should happen.
        sslConfigurableSocket.setHostnameVerification(false);
        verify(mockSocket, never()).getSSLParameters();
        verify(mockSocket, never()).setSSLParameters(any(SSLParameters.class));
    }

    @Test
    public void setHostnameVerification_multipleCalls_idempotentBehaviour() {
        SSLParameters params = new SSLParameters();
        when(mockSocket.getSSLParameters()).thenReturn(params);

        // First call – enables verification.
        sslConfigurableSocket.setHostnameVerification(true);
        // Second call – should overwrite with the same value again.
        sslConfigurableSocket.setHostnameVerification(true);

        // Verify that getSSLParameters was called twice and setSSLParameters twice.
        verify(mockSocket, times(2)).getSSLParameters();
        verify(mockSocket, times(2)).setSSLParameters(any(SSLParameters.class));

        // The final parameter must still have the algorithm set.
        ArgumentCaptor<SSLParameters> captor = ArgumentCaptor.forClass(SSLParameters.class);
        verify(mockSocket, times(2)).setSSLParameters(captor.capture());
        for (SSLParameters p : captor.getAllValues()) {
            assertThat(p.getEndpointIdentificationAlgorithm(), is("HTTPS"));
        }
    }
}
