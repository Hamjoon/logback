package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setHostnameVerification_Test {

    @Mock
    SSLSocket delegate;

    @Mock
    SSLParameters sslParameters;

    SSLConfigurableSocket socket;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the delegate to return a mocked SSLParameters instance.
        // Use lenient stubbing because some tests (e.g., falseDoesNothing) do not trigger this call.
        lenient().when(delegate.getSSLParameters()).thenReturn(sslParameters);
        // Create the object under test.
        socket = new SSLConfigurableSocket(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        clearInvocations(delegate, sslParameters);
    }

    @Test
    void setHostnameVerification_falseDoesNothing() {
        // Given
        boolean hostnameVerification = false;
        // When
        socket.setHostnameVerification(hostnameVerification);
        // Then
        // No interaction with the delegate should have happened.
        verify(delegate, never()).getSSLParameters();
        verify(delegate, never()).setSSLParameters(any());
        // No interaction with the SSLParameters mock either.
        verifyNoInteractions(sslParameters);
    }

    @Test
    void setHostnameVerification_trueConfiguresEndpointIdentification() {
        // Given
        boolean hostnameVerification = true;
        // When
        socket.setHostnameVerification(hostnameVerification);
        // Then
        // The delegate must be asked for its SSLParameters.
        verify(delegate, times(1)).getSSLParameters();
        // The SSLParameters instance must have its endpoint identification algorithm set.
        verify(sslParameters, times(1)).setEndpointIdentificationAlgorithm("HTTPS");
        // The modified SSLParameters must be set back on the delegate.
        verify(delegate, times(1)).setSSLParameters(sslParameters);
    }

    @Test
    void setHostnameVerification_exceptionOnGet_propagates() {
        // Given: delegate throws when getSSLParameters() is invoked.
        RuntimeException thrown = new RuntimeException("failed to get parameters");
        when(delegate.getSSLParameters()).thenThrow(thrown);
        boolean hostnameVerification = true;
        // When / Then: the exception propagates and setSSLParameters is never called.
        RuntimeException ex = assertThrows(RuntimeException.class, () -> socket.setHostnameVerification(hostnameVerification), "Expected exception to propagate");
        assertSame(thrown, ex, "The same exception instance should be re‑thrown");
        verify(delegate, times(1)).getSSLParameters();
        verify(delegate, never()).setSSLParameters(any());
        // No interaction with sslParameters mock because we never obtained it.
        verifyNoInteractions(sslParameters);
    }

    @Test
    void setHostnameVerification_exceptionOnSet_propagatesAfterConfiguration() {
        // Given: delegate.setSSLParameters throws an IllegalArgumentException.
        IllegalArgumentException thrown = new IllegalArgumentException("invalid parameters");
        doThrow(thrown).when(delegate).setSSLParameters(sslParameters);
        boolean hostnameVerification = true;
        // When / Then: the exception propagates after the endpoint algorithm has been set.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> socket.setHostnameVerification(hostnameVerification), "Expected IllegalArgumentException to propagate");
        assertSame(thrown, ex, "The same exception instance should be re‑thrown");
        // Verify the order of interactions: getSSLParameters -> setEndpointIdentificationAlgorithm -> setSSLParameters.
        InOrder inOrder = inOrder(delegate, sslParameters);
        inOrder.verify(delegate).getSSLParameters();
        inOrder.verify(sslParameters).setEndpointIdentificationAlgorithm("HTTPS");
        inOrder.verify(delegate).setSSLParameters(sslParameters);
    }

    @Test
    void setHostnameVerification_nullSslParameters_throwsNPE() {
        // Given: delegate returns null for SSLParameters.
        when(delegate.getSSLParameters()).thenReturn(null);
        boolean hostnameVerification = true;
        // When / Then: a NullPointerException is thrown when the method tries to call
        // setEndpointIdentificationAlgorithm on the null reference.
        NullPointerException ex = assertThrows(NullPointerException.class, () -> socket.setHostnameVerification(hostnameVerification), "Expected NullPointerException due to null SSLParameters");
        // The exact message is not defined by the implementation, so we only assert the type.
        // Verify that getSSLParameters was called exactly once and no further interaction occurs.
        verify(delegate, times(1)).getSSLParameters();
        verify(delegate, never()).setSSLParameters(any());
        // Since sslParameters mock is not used (null returned), ensure no interactions.
        verifyNoInteractions(sslParameters);
    }
}
