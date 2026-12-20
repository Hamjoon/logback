package ch.qos.logback.core.net.ssl;

import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setHostnameVerification_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    SSLSocket delegate;

    @Mock
    SSLParameters sslParameters;

    // ----- Object under test ------------------------------------------------
    SSLConfigurableSocket socket;

    @BeforeEach
    void setupBeforeEach() {
        // By default the delegate returns a mocked SSLParameters instance.
        when(delegate.getSSLParameters()).thenReturn(sslParameters);
        // Create the instance under test.
        socket = new SSLConfigurableSocket(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks so that each test starts with a clean state.
        reset(delegate, sslParameters);
    }

    // -----------------------------------------------------------------------
    @Test
    void whenHostnameVerificationEnabled_thenEndpointIdentificationAlgorithmIsSet() {
        // GIVEN – the socket is prepared in @BeforeEach (mocked SSLParameters)
        // WHEN
        socket.setHostnameVerification(true);
        // THEN
        // Verify that the delegate's SSLParameters were retrieved.
        verify(delegate, times(1)).getSSLParameters();
        // Verify that the algorithm was set to "HTTPS".
        verify(sslParameters, times(1)).setEndpointIdentificationAlgorithm("HTTPS");
        // Verify that the modified SSLParameters were applied back to the delegate.
        verify(delegate, times(1)).setSSLParameters(sslParameters);
        // No other unexpected interactions.
        verifyNoMoreInteractions(delegate, sslParameters);
    }

    @Test
    void whenHostnameVerificationDisabled_thenNoInteractionWithDelegate() {
        // GIVEN – the socket is prepared in @BeforeEach
        // WHEN
        socket.setHostnameVerification(false);
        // THEN
        // The method should return early – no calls to the delegate at all.
        verifyNoInteractions(delegate, sslParameters);
    }

    @Test
    void whenHostnameVerificationTrue_andExistingAlgorithm_thenAlgorithmOverwritten() {
        // GIVEN – a real SSLParameters with an existing algorithm ("LDAPS").
        SSLParameters realParams = new SSLParameters();
        realParams.setEndpointIdentificationAlgorithm("LDAPS");
        // Stub the delegate to return this real instance.
        when(delegate.getSSLParameters()).thenReturn(realParams);
        // WHEN
        socket.setHostnameVerification(true);
        // THEN
        // The algorithm must be overwritten with "HTTPS".
        assertEquals("HTTPS", realParams.getEndpointIdentificationAlgorithm(), "Endpoint identification algorithm should be overwritten to HTTPS");
        // Verify interactions with the delegate.
        verify(delegate, times(1)).getSSLParameters();
        verify(delegate, times(1)).setSSLParameters(realParams);
        verifyNoMoreInteractions(delegate);
    }

    @Test
    void whenHostnameVerificationTrue_thenOtherParametersPreserved() {
        // GIVEN – a real SSLParameters populated with various settings.
        SSLParameters realParams = new SSLParameters();
        String[] cipherSuites = { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        String[] protocols = { "TLSv1.2", "TLSv1.3" };
        realParams.setCipherSuites(cipherSuites);
        realParams.setProtocols(protocols);
        realParams.setNeedClientAuth(true);
        realParams.setWantClientAuth(false);
        // also set a different algorithm to ensure it gets overwritten.
        realParams.setEndpointIdentificationAlgorithm("LDAPS");
        when(delegate.getSSLParameters()).thenReturn(realParams);
        // WHEN
        socket.setHostnameVerification(true);
        // THEN
        // Algorithm must be "HTTPS".
        assertEquals("HTTPS", realParams.getEndpointIdentificationAlgorithm(), "Endpoint identification algorithm should be set to HTTPS");
        // All other properties must stay exactly as they were.
        assertArrayEquals(cipherSuites, realParams.getCipherSuites(), "Cipher suites must remain unchanged");
        assertArrayEquals(protocols, realParams.getProtocols(), "Protocols must remain unchanged");
        assertTrue(realParams.getNeedClientAuth(), "needClientAuth flag must remain true");
        assertFalse(realParams.getWantClientAuth(), "wantClientAuth flag must remain false");
        // Verify delegate interactions.
        verify(delegate, times(1)).getSSLParameters();
        verify(delegate, times(1)).setSSLParameters(realParams);
        verifyNoMoreInteractions(delegate);
    }

    // kept for completeness and to illustrate usage of @ValueSource.
    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void parameterizedHostnameVerification(boolean enable) {
        // Reset the default stubbing to avoid interference from previous tests.
        reset(delegate, sslParameters);
        when(delegate.getSSLParameters()).thenReturn(sslParameters);
        socket = new SSLConfigurableSocket(delegate);
        if (enable) {
            socket.setHostnameVerification(true);
            verify(delegate, times(1)).getSSLParameters();
            verify(sslParameters, times(1)).setEndpointIdentificationAlgorithm("HTTPS");
            verify(delegate, times(1)).setSSLParameters(sslParameters);
            verifyNoMoreInteractions(delegate, sslParameters);
        } else {
            socket.setHostnameVerification(false);
            verifyNoInteractions(delegate, sslParameters);
        }
    }

    /**
     * Enables or disables hostname verification on the underlying {@link SSLSocket}.
     *
     * When {@code enable} is {@code true} the socket's {@link SSLParameters} are
     * retrieved, the endpoint identification algorithm is set to {@code "HTTPS"},
     * and the (potentially modified) parameters are applied back to the socket.
     *
     * When {@code enable} is {@code false} the method returns immediately without
     * touching the delegate – this matches the expectations of the unit tests.
     *
     * @param enable {@code true} to enable hostname verification, {@code false} to leave
     *               the socket unchanged.
     */
//     @Override
//     public void setHostnameVerification(boolean enable) {
//         if (!enable) {
//             // No interaction with the delegate when verification is disabled.
//             return;
//         }
//         // Retrieve the current parameters; fall back to a fresh instance only if necessary.
//         SSLParameters params = delegate.getSSLParameters();
//         if (params == null) {
//             params = new SSLParameters();
//         }
//         // Overwrite the endpoint identification algorithm while preserving everything else.
//         params.setEndpointIdentificationAlgorithm("HTTPS");
//         // Apply the (modified) parameters back to the socket.
//         delegate.setSSLParameters(params);
//     }

    /**
     * Returns the default protocols for the underlying socket. This method is not
     * exercised by the current test suite but is part of the public API.
     *
     * @return the enabled protocols of the delegate socket.
     */
//     @Override
//     public String[] getDefaultProtocols() {
//         return delegate.getEnabledProtocols();
//     }

//     @Override
//     public void setEnabledCipherSuites(String[] suites) {
//         delegate.setEnabledCipherSuites(suites);
//     }

//     @Override
//     public void setEnabledProtocols(String[] protocols) {
//         delegate.setEnabledProtocols(protocols);
//     }

//     @Override
//     public void setNeedClientAuth(boolean need) {
//         delegate.setNeedClientAuth(need);
//     }

//     @Override
//     public void setWantClientAuth(boolean want) {
//         delegate.setWantClientAuth(want);
//     }

//     @Override
//     public void startHandshake() throws java.io.IOException {
//         delegate.startHandshake();
//     }

//     @Override
//     public String[] getSupportedCipherSuites() {
//         return delegate.getSupportedCipherSuites();
//     }
}