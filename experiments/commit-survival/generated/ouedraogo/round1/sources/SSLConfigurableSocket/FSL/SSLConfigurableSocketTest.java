package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;

/**
 * Unit tests for {@link SSLConfigurableSocket}.
 *
 * The tests verify that the wrapper forwards all calls to the underlying {@link SSLSocket}
 * and that hostname verification logic correctly manipulates {@link SSLParameters}.
 */
public class SSLConfigurableSocketTest {

    private SSLSocket mockSocket;
    private SSLConfigurableSocket wrapper;

    @Before
    public void setUp() {
        mockSocket = mock(SSLSocket.class);
        wrapper = new SSLConfigurableSocket(mockSocket);
    }

    // -----------------------------------------------------------------------
    // Protocol related methods
    // -----------------------------------------------------------------------

    @Test
    public void getDefaultProtocols_ForwardsToDelegate() {
        String[] enabled = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockSocket.getEnabledProtocols()).thenReturn(enabled);

        String[] result = wrapper.getDefaultProtocols();

        assertThat(result, is(sameInstance(enabled)));
        verify(mockSocket, times(1)).getEnabledProtocols();
    }

    @Test
    public void getSupportedProtocols_ForwardsToDelegate() {
        String[] supported = new String[] { "TLSv1", "TLSv1.1", "TLSv1.2", "TLSv1.3" };
        when(mockSocket.getSupportedProtocols()).thenReturn(supported);

        String[] result = wrapper.getSupportedProtocols();

        assertThat(result, is(sameInstance(supported)));
        verify(mockSocket, times(1)).getSupportedProtocols();
    }

    @Test
    public void setEnabledProtocols_PassesArrayToDelegate() {
        String[] protocols = new String[] { "TLSv1.3" };
        wrapper.setEnabledProtocols(protocols);
        verify(mockSocket, times(1)).setEnabledProtocols(protocols);
    }

    @Test
    public void setEnabledProtocols_AllowsNullArray() {
        // The wrapper should simply forward a null value; SSLSocket permits it.
        wrapper.setEnabledProtocols(null);
        verify(mockSocket, times(1)).setEnabledProtocols((String[]) isNull());
    }

    // -----------------------------------------------------------------------
    // Cipher suite related methods
    // -----------------------------------------------------------------------

    @Test
    public void getDefaultCipherSuites_ForwardsToDelegate() {
        String[] suites = new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        when(mockSocket.getEnabledCipherSuites()).thenReturn(suites);

        String[] result = wrapper.getDefaultCipherSuites();

        assertThat(result, is(sameInstance(suites)));
        verify(mockSocket, times(1)).getEnabledCipherSuites();
    }

    @Test
    public void getSupportedCipherSuites_ForwardsToDelegate() {
        String[] suites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        when(mockSocket.getSupportedCipherSuites()).thenReturn(suites);

        String[] result = wrapper.getSupportedCipherSuites();

        assertThat(result, is(sameInstance(suites)));
        verify(mockSocket, times(1)).getSupportedCipherSuites();
    }

    @Test
    public void setEnabledCipherSuites_PassesArrayToDelegate() {
        String[] suites = new String[] { "TLS_RSA_WITH_AES_128_GCM_SHA256" };
        wrapper.setEnabledCipherSuites(suites);
        verify(mockSocket, times(1)).setEnabledCipherSuites(suites);
    }

    @Test
    public void setEnabledCipherSuites_AllowsNullArray() {
        wrapper.setEnabledCipherSuites(null);
        verify(mockSocket, times(1)).setEnabledCipherSuites((String[]) isNull());
    }

    // -----------------------------------------------------------------------
    // Client authentication methods
    // -----------------------------------------------------------------------

    @Test
    public void setNeedClientAuth_DelegatesCorrectly() {
        wrapper.setNeedClientAuth(true);
        verify(mockSocket, times(1)).setNeedClientAuth(true);

        wrapper.setNeedClientAuth(false);
        verify(mockSocket, times(1)).setNeedClientAuth(false);
    }

    @Test
    public void setWantClientAuth_DelegatesCorrectly() {
        wrapper.setWantClientAuth(true);
        verify(mockSocket, times(1)).setWantClientAuth(true);

        wrapper.setWantClientAuth(false);
        verify(mockSocket, times(1)).setWantClientAuth(false);
    }

    // -----------------------------------------------------------------------
    // Hostname verification
    // -----------------------------------------------------------------------

    @Test
    public void setHostnameVerification_DisabledDoesNothing() {
        // When hostname verification is disabled the method should return early.
        wrapper.setHostnameVerification(false);
        // No interaction with getSSLParameters or setSSLParameters should happen.
        verify(mockSocket, never()).getSSLParameters();
        verify(mockSocket, never()).setSSLParameters(any(SSLParameters.class));
    }

    @Test
    public void setHostnameVerification_EnabledUpdatesSSLParameters() {
        SSLParameters originalParams = new SSLParameters();
        // Ensure the original algorithm is null so we can see the change.
        assertNull(originalParams.getEndpointIdentificationAlgorithm());

        when(mockSocket.getSSLParameters()).thenReturn(originalParams);

        wrapper.setHostnameVerification(true);

        // Capture the SSLParameters that was passed to setSSLParameters.
        verify(mockSocket, times(1)).setSSLParameters(argThat(params ->
                "HTTPS".equals(params.getEndpointIdentificationAlgorithm())
        ));

        // Also verify that the original instance was mutated (the wrapper uses the same object).
        assertEquals("HTTPS", originalParams.getEndpointIdentificationAlgorithm());
    }

    @Test
    public void setHostnameVerification_EnabledWithPreexistingAlgorithmOverwritesIt() {
        SSLParameters params = new SSLParameters();
        params.setEndpointIdentificationAlgorithm("OLD");
        when(mockSocket.getSSLParameters()).thenReturn(params);

        wrapper.setHostnameVerification(true);

        verify(mockSocket, times(1)).setSSLParameters(argThat(p ->
                "HTTPS".equals(p.getEndpointIdentificationAlgorithm())
        ));
        assertEquals("HTTPS", params.getEndpointIdentificationAlgorithm());
    }

    // -----------------------------------------------------------------------
    // Integration sanity test (uses a real SSLSocket from the JDK)
    // -----------------------------------------------------------------------

    @Test
    public void integration_WithRealSSLSocket_DoesNotThrow() throws Exception {
        // The JDK provides a concrete SSLSocket implementation via SSLSocketFactory.
        // This test simply ensures that the wrapper can be instantiated with a real socket
        // and that calling the methods does not raise unexpected exceptions.
        javax.net.ssl.SSLSocketFactory factory = (javax.net.ssl.SSLSocketFactory) javax.net.ssl.SSLSocketFactory.getDefault();
        try (SSLSocket realSocket = (SSLSocket) factory.createSocket()) {
            SSLConfigurableSocket realWrapper = new SSLConfigurableSocket(realSocket);

            // Call a subset of methods; we are not asserting values because they depend on the runtime environment.
            realWrapper.getDefaultProtocols();
            realWrapper.getSupportedCipherSuites();
            realWrapper.setEnabledProtocols(realWrapper.getDefaultProtocols());
            realWrapper.setEnabledCipherSuites(realWrapper.getDefaultCipherSuites());
            realWrapper.setNeedClientAuth(false);
            realWrapper.setWantClientAuth(false);
            realWrapper.setHostnameVerification(false);
        }
        // If we reach here, no exception was thrown.
    }
}
