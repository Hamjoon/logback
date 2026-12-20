package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setWantClientAuth_Test {

    /**
     * Mocked delegate socket used for verification.
     */
    @Mock
    private SSLSocket mockDelegate;

    /**
     * Instance under test.
     */
    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initializes @Mock fields, we just need to create the wrapper.
        sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
    }

    @Test
    void whenWantClientAuthIsTrue_thenDelegateReceivesTrue() {
        // given
        boolean wantAuth = true;
        // when
        sslConfigurableSocket.setWantClientAuth(wantAuth);
        // then
        verify(mockDelegate).setWantClientAuth(true);
    }

    @Test
    void whenWantClientAuthIsFalse_thenDelegateReceivesFalse() {
        // given
        boolean wantAuth = false;
        // when
        sslConfigurableSocket.setWantClientAuth(wantAuth);
        // then
        verify(mockDelegate).setWantClientAuth(false);
    }

    @ParameterizedTest(name = "setWantClientAuth({0}) should delegate to SSLSocket")
    @CsvSource({ "true", "false" })
    void whenWantClientAuthIsDelegated_thenDelegateReceivesSameValue(boolean wantAuth) {
        // when
        sslConfigurableSocket.setWantClientAuth(wantAuth);
        // then
        verify(mockDelegate, times(1)).setWantClientAuth(wantAuth);
        // No other interactions are expected.
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void whenDelegateThrowsIllegalStateException_thenItIsPropagated() {
        // Simulate a delegate that is not connected and throws IllegalStateException.
        doThrow(new IllegalStateException("socket not connected")).when(mockDelegate).setWantClientAuth(true);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> sslConfigurableSocket.setWantClientAuth(true));
        assertEquals("socket not connected", thrown.getMessage());
        verify(mockDelegate, times(1)).setWantClientAuth(true);
    }

    @Test
    void whenDelegateThrowsIllegalArgumentException_thenItIsPropagated() {
        doThrow(new IllegalArgumentException("invalid argument")).when(mockDelegate).setWantClientAuth(true);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setWantClientAuth(true));
        assertEquals("invalid argument", thrown.getMessage());
        verify(mockDelegate, times(1)).setWantClientAuth(true);
    }

    @Test
    void whenDelegateThrowsSecurityException_thenItIsPropagated() {
        doThrow(new SecurityException("operation not permitted")).when(mockDelegate).setWantClientAuth(false);
        SecurityException thrown = assertThrows(SecurityException.class, () -> sslConfigurableSocket.setWantClientAuth(false));
        assertEquals("operation not permitted", thrown.getMessage());
        verify(mockDelegate, times(1)).setWantClientAuth(false);
    }

    @Test
    void whenDelegateThrowsRuntimeException_thenItIsPropagated() {
        doThrow(new RuntimeException("generic runtime failure")).when(mockDelegate).setWantClientAuth(true);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> sslConfigurableSocket.setWantClientAuth(true));
        assertEquals("generic runtime failure", thrown.getMessage());
        verify(mockDelegate, times(1)).setWantClientAuth(true);
    }

    @Test
    void whenDelegateIsNull_thenCallingSetWantClientAuthThrowsNullPointerException() {
        // Construct the wrapper with a null delegate (allowed by the constructor signature).
        SSLConfigurableSocket socketWithNullDelegate = new SSLConfigurableSocket(null);
        // The call should result in an NPE because the underlying delegate is null.
        NullPointerException npe = assertThrows(NullPointerException.class, () -> socketWithNullDelegate.setWantClientAuth(false));
        // Optional: verify the exception message mentions the delegate (implementation‑specific).
        // This assertion is defensive – some JVMs may produce a generic message.
        assertNotNull(npe.getMessage());
    }
}
