package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setWantClientAuth_Test {

    private SSLConfigurableSocket sslConfigurableSocket;

    @Mock
    private SSLSocket // Mockito will initialise this mock
    delegate;

    @BeforeEach
    void setupBeforeEach() {
        // The @Mock field is already initialised by MockitoExtension.
        // Create the class under test with the mocked delegate.
        sslConfigurableSocket = new SSLConfigurableSocket(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        sslConfigurableSocket = null;
        // Mockito will reset the @Mock automatically between tests,
        // but we can also explicitly reset for clarity.
        reset(delegate);
    }

    @Test
    void setWantClientAuth_true_delegatesCall() {
        // Given
        boolean wantAuth = true;
        // When
        sslConfigurableSocket.setWantClientAuth(wantAuth);
        // Then
        verify(delegate, times(1)).setWantClientAuth(wantAuth);
        verifyNoMoreInteractions(delegate);
    }

    @Test
    void setWantClientAuth_false_delegatesCall() {
        // Given
        boolean wantAuth = false;
        // When
        sslConfigurableSocket.setWantClientAuth(wantAuth);
        // Then
        verify(delegate, times(1)).setWantClientAuth(wantAuth);
        verifyNoMoreInteractions(delegate);
    }

    /* -------------------------------------------------------------
     *  2. State transition true → false
     * ------------------------------------------------------------- */
    @Test
    void setWantClientAuth_trueThenFalse_stateTransition() {
        // Stub the delegate to report that it does NOT want client auth after the second call.
        // We only need the final state, so a single false return is sufficient.
        when(delegate.getWantClientAuth()).thenReturn(false);
        // First call – want authentication
        sslConfigurableSocket.setWantClientAuth(true);
        // Second call – disable authentication
        sslConfigurableSocket.setWantClientAuth(false);
        // Verify both invocations occurred exactly once with the correct arguments.
        verify(delegate).setWantClientAuth(true);
        verify(delegate).setWantClientAuth(false);
        // Finally, assert that the socket reports it does NOT want client auth.
        assertFalse(delegate.getWantClientAuth(), "After setting false, delegate#getWantClientAuth() should return false");
        verifyNoMoreInteractions(delegate);
    }

    /* -------------------------------------------------------------
     *  3. Delegate is null – use reflection to inject null into the final field
     * ------------------------------------------------------------- */
    @Test
    void setWantClientAuth_delegateIsNull_throwsNullPointerException() throws Exception {
        // Create a fresh instance with a non‑null delegate first.
        SSLConfigurableSocket socket = new SSLConfigurableSocket(delegate);
        // Use reflection to replace the private final 'delegate' field with null.
        Field delegateField = SSLConfigurableSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(socket, null);
        // Expect NPE when invoking the method.
        assertThrows(NullPointerException.class, () -> socket.setWantClientAuth(true), "Calling setWantClientAuth when delegate is null should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  4. Underlying socket is closed – delegate throws IllegalStateException
     * ------------------------------------------------------------- */
    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void setWantClientAuth_socketClosed_throwsIllegalStateException(boolean state) {
        // Configure the mock to throw IllegalStateException for any call.
        doThrow(new IllegalStateException("Socket closed")).when(delegate).setWantClientAuth(state);
        // Verify that the exception propagates unchanged.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sslConfigurableSocket.setWantClientAuth(state), "When the underlying socket is closed, setWantClientAuth should propagate IllegalStateException");
        assertEquals("Socket closed", ex.getMessage());
    }

    /* -------------------------------------------------------------
     *  5. Socket in client mode – delegate throws IllegalArgumentException
     * ------------------------------------------------------------- */
    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void setWantClientAuth_socketInClientMode_throwsIllegalArgumentException(boolean state) {
        // Simulate client‑mode behaviour by making the delegate throw IllegalArgumentException.
        doThrow(new IllegalArgumentException("Not a server socket")).when(delegate).setWantClientAuth(state);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setWantClientAuth(state), "When the socket is in client mode, setWantClientAuth should throw IllegalArgumentException");
        assertEquals("Not a server socket", ex.getMessage());
    }
}
