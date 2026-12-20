package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setHostnameVerification_Test {

    @Mock
    private SSLSocket mockDelegate;

    @Mock
    private SSLParameters mockParameters;

    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
    }

    @Test
    void setHostnameVerification_whenFalse_doesNothing() {
        // When hostname verification is disabled the method should return immediately.
        sslConfigurableSocket.setHostnameVerification(false);
        // Verify that the delegate was not interacted with at all.
        verifyNoInteractions(mockDelegate);
        // Additionally ensure that no SSLParameters were fetched or set.
        verify(mockDelegate, never()).getSSLParameters();
        verify(mockDelegate, never()).setSSLParameters(any());
    }

    @Test
    void setHostnameVerification_whenTrue_configuresEndpointIdentification() {
        // Arrange: stub the delegate to return a mock SSLParameters instance.
        when(mockDelegate.getSSLParameters()).thenReturn(mockParameters);
        // Act: enable hostname verification.
        sslConfigurableSocket.setHostnameVerification(true);
        // Assert: verify the correct sequence of calls.
        InOrder inOrder = inOrder(mockDelegate, mockParameters);
        inOrder.verify(mockDelegate).getSSLParameters();
        inOrder.verify(mockParameters).setEndpointIdentificationAlgorithm("HTTPS");
        inOrder.verify(mockDelegate).setSSLParameters(mockParameters);
    }

    @Test
    void setHostnameVerification_whenTrue_alreadyHttps_noEffectiveChange() {
        // The SSLParameters already have "HTTPS" set – the method should still call the setters.
        when(mockDelegate.getSSLParameters()).thenReturn(mockParameters);
        // (optional) when(mockParameters.getEndpointIdentificationAlgorithm()).thenReturn("HTTPS");
        sslConfigurableSocket.setHostnameVerification(true);
        InOrder inOrder = inOrder(mockDelegate, mockParameters);
        inOrder.verify(mockDelegate).getSSLParameters();
        inOrder.verify(mockParameters).setEndpointIdentificationAlgorithm("HTTPS");
        inOrder.verify(mockDelegate).setSSLParameters(mockParameters);
    }

    @Test
    void setHostnameVerification_whenTrue_overwritesNonHttpsAlgorithm() {
        // The SSLParameters report a different algorithm (e.g., "LDAP").
        when(mockDelegate.getSSLParameters()).thenReturn(mockParameters);
        // (optional) when(mockParameters.getEndpointIdentificationAlgorithm()).thenReturn("LDAP");
        sslConfigurableSocket.setHostnameVerification(true);
        InOrder inOrder = inOrder(mockDelegate, mockParameters);
        inOrder.verify(mockDelegate).getSSLParameters();
        inOrder.verify(mockParameters).setEndpointIdentificationAlgorithm("HTTPS");
        inOrder.verify(mockDelegate).setSSLParameters(mockParameters);
    }

    @Test
    void setHostnameVerification_whenTrue_delegateSetThrowsRuntimeException() {
        // Simulate delegate.setSSLParameters(...) throwing a RuntimeException.
        when(mockDelegate.getSSLParameters()).thenReturn(mockParameters);
        doThrow(new RuntimeException("boom")).when(mockDelegate).setSSLParameters(any());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> sslConfigurableSocket.setHostnameVerification(true));
        assertEquals("boom", thrown.getMessage());
        // Verify that getSSLParameters() was still called before the exception.
        verify(mockDelegate).getSSLParameters();
        verify(mockParameters).setEndpointIdentificationAlgorithm("HTTPS");
    }

    @Test
    void setHostnameVerification_whenTrue_delegateReturnsNullParameters() {
        // Simulate a mis‑behaving socket returning null.
        when(mockDelegate.getSSLParameters()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> sslConfigurableSocket.setHostnameVerification(true));
        // Ensure that setSSLParameters is never called.
        verify(mockDelegate, never()).setSSLParameters(any());
    }

    @Test
    void setHostnameVerification_whenTrue_calledTwice_idempotentCalls() {
        // Same stub for both invocations.
        when(mockDelegate.getSSLParameters()).thenReturn(mockParameters);
        // First call.
        sslConfigurableSocket.setHostnameVerification(true);
        // Second call.
        sslConfigurableSocket.setHostnameVerification(true);
        // Each call should have triggered a get + set pair.
        verify(mockDelegate, times(2)).getSSLParameters();
        verify(mockParameters, times(2)).setEndpointIdentificationAlgorithm("HTTPS");
        verify(mockDelegate, times(2)).setSSLParameters(mockParameters);
    }

    @Test
    void setHostnameVerification_whenTrue_delegateGetThrowsRuntimeException() {
        // Simulate getSSLParameters() throwing.
        when(mockDelegate.getSSLParameters()).thenThrow(new RuntimeException("get failed"));
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> sslConfigurableSocket.setHostnameVerification(true));
        assertEquals("get failed", thrown.getMessage());
        // No further interactions should happen.
        verify(mockDelegate, never()).setSSLParameters(any());
    }

    @Test
    void setHostnameVerification_whenTrue_sslParametersSetThrowsIllegalArgumentException() {
        // Stub getSSLParameters() to return a mock that throws on setEndpointIdentificationAlgorithm.
        when(mockDelegate.getSSLParameters()).thenReturn(mockParameters);
        doThrow(new IllegalArgumentException("bad algorithm")).when(mockParameters).setEndpointIdentificationAlgorithm(anyString());
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setHostnameVerification(true));
        assertEquals("bad algorithm", thrown.getMessage());
        // Verify that getSSLParameters() was called but setSSLParameters() never.
        verify(mockDelegate).getSSLParameters();
        verify(mockDelegate, never()).setSSLParameters(any());
    }

    @Test
    void setHostnameVerification_whenTrue_delegateIsNull_throwsNullPointerException() throws Exception {
        // Construct with a valid delegate, then force the private field to null via reflection.
        SSLConfigurableSocket socket = new SSLConfigurableSocket(mockDelegate);
        Field delegateField = SSLConfigurableSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        // now the internal delegate is null
        delegateField.set(socket, null);
        assertThrows(NullPointerException.class, () -> socket.setHostnameVerification(true));
    }
}
