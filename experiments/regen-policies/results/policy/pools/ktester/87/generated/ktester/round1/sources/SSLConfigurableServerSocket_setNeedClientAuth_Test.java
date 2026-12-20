package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setNeedClientAuth_Test {

    @Mock
    private SSLServerSocket delegate;

    private SSLConfigurableServerSocket sslConfigurableServerSocket;

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initialises @Mock fields, just create the wrapper
        sslConfigurableServerSocket = new SSLConfigurableServerSocket(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure no unexpected interactions with the mock
        verifyNoMoreInteractions(delegate);
    }

    @Test
    void setNeedClientAuth_true_delegatesCall() {
        // given
        boolean state = true;
        // when
        sslConfigurableServerSocket.setNeedClientAuth(state);
        // then
        verify(delegate, times(1)).setNeedClientAuth(state);
    }

    @Test
    void setNeedClientAuth_false_delegatesCall() {
        // given
        boolean state = false;
        // when
        sslConfigurableServerSocket.setNeedClientAuth(state);
        // then
        verify(delegate, times(1)).setNeedClientAuth(state);
    }

    @ParameterizedTest(name = "setNeedClientAuth({0}) delegates to SSLServerSocket")
    @ValueSource(booleans = { true, false })
    void setNeedClientAuth_delegatesCall(boolean state) {
        // when
        sslConfigurableServerSocket.setNeedClientAuth(state);
        // then
        verify(delegate, times(1)).setNeedClientAuth(state);
    }

    @Test
    void setNeedClientAuth_delegateThrowsIllegalArgumentException() {
        // Simulate delegate throwing IllegalArgumentException for an invalid state
        doThrow(new IllegalArgumentException("invalid state")).when(delegate).setNeedClientAuth(true);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> sslConfigurableServerSocket.setNeedClientAuth(true));
        assertEquals("invalid state", thrown.getMessage());
        verify(delegate, times(1)).setNeedClientAuth(true);
    }

    @Test
    void setNeedClientAuth_delegateThrowsSecurityException() {
        // Simulate delegate throwing SecurityException (e.g., insufficient permissions)
        doThrow(new SecurityException("no permission")).when(delegate).setNeedClientAuth(true);
        SecurityException thrown = assertThrows(SecurityException.class, () -> sslConfigurableServerSocket.setNeedClientAuth(true));
        assertEquals("no permission", thrown.getMessage());
        verify(delegate, times(1)).setNeedClientAuth(true);
    }

    @Test
    void setNeedClientAuth_delegateThrowsIllegalStateExceptionWhenClosed() {
        // Simulate delegate throwing IllegalStateException because the socket is closed
        doThrow(new IllegalStateException("socket closed")).when(delegate).setNeedClientAuth(true);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> sslConfigurableServerSocket.setNeedClientAuth(true));
        assertEquals("socket closed", thrown.getMessage());
        verify(delegate, times(1)).setNeedClientAuth(true);
    }

    @Test
    void setNeedClientAuth_delegateThrowsRuntimeException() {
        // Simulate an unexpected runtime failure
        doThrow(new RuntimeException("unexpected error")).when(delegate).setNeedClientAuth(false);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> sslConfigurableServerSocket.setNeedClientAuth(false));
        assertEquals("unexpected error", thrown.getMessage());
        verify(delegate, times(1)).setNeedClientAuth(false);
    }

    @Test
    void setNeedClientAuth_nullDelegate_throwsNullPointerException() {
        // Create a wrapper with a null delegate – the class does not guard against it
        SSLConfigurableServerSocket socketWithNullDelegate = new SSLConfigurableServerSocket(null);
        assertThrows(NullPointerException.class, () -> socketWithNullDelegate.setNeedClientAuth(true));
        // No mock to verify here because the delegate is null
    }

    @Test
    void setNeedClientAuth_repeatedDifferentValues() {
        // first call with true
        sslConfigurableServerSocket.setNeedClientAuth(true);
        // second call with false
        sslConfigurableServerSocket.setNeedClientAuth(false);
        // verify each call happened exactly once in order
        InOrder inOrder = inOrder(delegate);
        inOrder.verify(delegate).setNeedClientAuth(true);
        inOrder.verify(delegate).setNeedClientAuth(false);
    }

    @Test
    void setNeedClientAuth_repeatedSameValue() {
        // two consecutive calls with false
        sslConfigurableServerSocket.setNeedClientAuth(false);
        sslConfigurableServerSocket.setNeedClientAuth(false);
        // total of two invocations with false
        verify(delegate, times(2)).setNeedClientAuth(false);
    }
}