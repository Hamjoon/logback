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
 * Comprehensive JUnit‑4 test suite for {@link SSLConfigurableSocket}.
 *
 * <p>This suite follows the “three‑expert” scenario: each public method of
 * {@code SSLConfigurableSocket} is exercised by a single, focused test case
 * that demonstrates a typical usage, an edge case and verifies that the
 * underlying {@link SSLSocket} delegate is used correctly.</p>
 */
@RunWith(MockitoJUnitRunner.class)
public class SSLConfigurableSocketTest {

    @Mock
    private SSLSocket mockSocket;

    private SSLConfigurableSocket configurableSocket;

    @Before
    public void setUp() {
        // The wrapper is instantiated once per test method.
        configurableSocket = new SSLConfigurableSocket(mockSocket);
    }

    /* --------------------------------------------------------------------- */
    /*  getDefaultProtocols() – simply forwards the call to the delegate.   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetDefaultProtocols_returnsDelegateValue() {
        String[] expected = {"TLSv1.2", "TLSv1.3"};
        when(mockSocket.getEnabledProtocols()).thenReturn(expected);

        String[] actual = configurableSocket.getDefaultProtocols();

        assertArrayEquals("Should return the exact array from the delegate",
                expected, actual);
        verify(mockSocket, times(1)).getEnabledProtocols();
    }

    /* --------------------------------------------------------------------- */
    /*  getSupportedProtocols() – forwards the call to the delegate.        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetSupportedProtocols_returnsDelegateValue() {
        String[] expected = {"TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3"};
        when(mockSocket.getSupportedProtocols()).thenReturn(expected);

        String[] actual = configurableSocket.getSupportedProtocols();

        assertArrayEquals(expected, actual);
        verify(mockSocket, times(1)).getSupportedProtocols();
    }

    /* --------------------------------------------------------------------- */
    /*  setEnabledProtocols(String[]) – delegates the array unchanged.      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetEnabledProtocols_delegatesCall() {
        String[] protocols = {"TLSv1.2"};
        // No need to stub; we only verify the interaction.
        configurableSocket.setEnabledProtocols(protocols);

        verify(mockSocket, times(1)).setEnabledProtocols(eq(protocols));
    }

    @Test
    public void testSetEnabledProtocols_allowsNullArray() {
        // Null is a legal argument for the underlying SSLSocket API.
        configurableSocket.setEnabledProtocols(null);
        verify(mockSocket, times(1)).setEnabledProtocols(isNull(String[].class));
    }

    /* --------------------------------------------------------------------- */
    /*  getDefaultCipherSuites() – forwards to delegate.                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetDefaultCipherSuites_returnsDelegateValue() {
        String[] expected = {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256",
                             "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384"};
        when(mockSocket.getEnabledCipherSuites()).thenReturn(expected);

        String[] actual = configurableSocket.getDefaultCipherSuites();

        assertArrayEquals(expected, actual);
        verify(mockSocket, times(1)).getEnabledCipherSuites();
    }

    /* --------------------------------------------------------------------- */
    /*  getSupportedCipherSuites() – forwards to delegate.                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetSupportedCipherSuites_returnsDelegateValue() {
        String[] expected = {"TLS_RSA_WITH_AES_128_CBC_SHA",
                             "TLS_RSA_WITH_AES_256_CBC_SHA"};
        when(mockSocket.getSupportedCipherSuites()).thenReturn(expected);

        String[] actual = configurableSocket.getSupportedCipherSuites();

        assertArrayEquals(expected, actual);
        verify(mockSocket, times(1)).getSupportedCipherSuites();
    }

    /* --------------------------------------------------------------------- */
    /*  setEnabledCipherSuites(String[]) – delegates unchanged.             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetEnabledCipherSuites_delegatesCall() {
        String[] suites = {"TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256"};
        configurableSocket.setEnabledCipherSuites(suites);
        verify(mockSocket, times(1)).setEnabledCipherSuites(eq(suites));
    }

    @Test
    public void testSetEnabledCipherSuites_allowsEmptyArray() {
        String[] empty = new String[0];
        configurableSocket.setEnabledCipherSuites(empty);
        verify(mockSocket, times(1)).setEnabledCipherSuites(eq(empty));
    }

    /* --------------------------------------------------------------------- */
    /*  setNeedClientAuth(boolean) – forwards the boolean flag.             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetNeedClientAuth_delegatesTrue() {
        configurableSocket.setNeedClientAuth(true);
        verify(mockSocket, times(1)).setNeedClientAuth(eq(true));
    }

    @Test
    public void testSetNeedClientAuth_delegatesFalse() {
        configurableSocket.setNeedClientAuth(false);
        verify(mockSocket, times(1)).setNeedClientAuth(eq(false));
    }

    /* --------------------------------------------------------------------- */
    /*  setWantClientAuth(boolean) – forwards the boolean flag.             */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetWantClientAuth_delegatesTrue() {
        configurableSocket.setWantClientAuth(true);
        verify(mockSocket, times(1)).setWantClientAuth(eq(true));
    }

    @Test
    public void testSetWantClientAuth_delegatesFalse() {
        configurableSocket.setWantClientAuth(false);
        verify(mockSocket, times(1)).setWantClientAuth(eq(false));
    }

    /* --------------------------------------------------------------------- */
    /*  setHostnameVerification(boolean) – two distinct behaviours.        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testSetHostnameVerification_falseDoesNothing() {
        // When verification is disabled the delegate must not be touched.
        configurableSocket.setHostnameVerification(false);
        verify(mockSocket, never()).getSSLParameters();
        verify(mockSocket, never()).setSSLParameters(any(SSLParameters.class));
    }

    @Test
    public void testSetHostnameVerification_trueSetsAlgorithm() {
        // Prepare a mutable SSLParameters instance that the mock will return.
        SSLParameters originalParams = new SSLParameters();
        // Ensure the algorithm is initially null to detect the change.
        assertNull("Pre‑condition: algorithm should be null", originalParams.getEndpointIdentificationAlgorithm());
        when(mockSocket.getSSLParameters()).thenReturn(originalParams);

        configurableSocket.setHostnameVerification(true);

        // Capture the parameters passed to setSSLParameters.
        ArgumentCaptor<SSLParameters> captor = ArgumentCaptor.forClass(SSLParameters.class);
        verify(mockSocket, times(1)).setSSLParameters(captor.capture());

        SSLParameters passed = captor.getValue();
        assertThat("Endpoint identification algorithm must be set to HTTPS",
                passed.getEndpointIdentificationAlgorithm(), equalTo("HTTPS"));
        // Also verify that the same instance (or a clone with the same state) was used.
        // The implementation re‑uses the same object; we accept either.
        assertTrue("The SSLParameters object should be the one returned by getSSLParameters",
                passed == originalParams || passed.equals(originalParams));
    }
}
