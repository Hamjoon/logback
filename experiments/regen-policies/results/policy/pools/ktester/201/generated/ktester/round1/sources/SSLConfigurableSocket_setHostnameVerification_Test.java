package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import java.util.Arrays;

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
}
