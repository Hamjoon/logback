package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InOrder;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setWantClientAuth_Test {

    @Mock
    private SSLServerSocket // mocked SSLServerSocket
    mockDelegate;

    // class under test
    private SSLConfigurableServerSocket configurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // The mock is injected by Mockito via the @Mock annotation.
        // Create the wrapper with the mocked delegate.
        configurableSocket = new SSLConfigurableServerSocket(mockDelegate);
    }

    @Test
    void setWantClientAuth_true_isDelegated() {
        // given
        boolean wantAuth = true;
        // when
        configurableSocket.setWantClientAuth(wantAuth);
        // then
        verify(mockDelegate).setWantClientAuth(wantAuth);
    }

    @Test
    void setWantClientAuth_false_isDelegated() {
        // given
        boolean wantAuth = false;
        // when
        configurableSocket.setWantClientAuth(wantAuth);
        // then
        verify(mockDelegate).setWantClientAuth(wantAuth);
    }

    @ParameterizedTest(name = "setWantClientAuth({0}) repeated {1} times")
    @CsvSource({ "true, 2", "false, 3" })
    void setWantClientAuth_multipleCalls(boolean state, int repeat) {
        // when: invoke the method repeatedly
        for (int i = 0; i < repeat; i++) {
            configurableSocket.setWantClientAuth(state);
        }
        // then: verify exact number of delegations
        verify(mockDelegate, times(repeat)).setWantClientAuth(state);
    }

    @Test
    void setWantClientAuth_toggle_trueThenFalse() {
        // when
        configurableSocket.setWantClientAuth(true);
        configurableSocket.setWantClientAuth(false);
        // then: order matters – use InOrder verification
        InOrder inOrder = inOrder(mockDelegate);
        inOrder.verify(mockDelegate).setWantClientAuth(true);
        inOrder.verify(mockDelegate).setWantClientAuth(false);
    }

    @Test
    void setWantClientAuth_toggle_falseThenTrue() {
        // when
        configurableSocket.setWantClientAuth(false);
        configurableSocket.setWantClientAuth(true);
        // then: verify order
        InOrder inOrder = inOrder(mockDelegate);
        inOrder.verify(mockDelegate).setWantClientAuth(false);
        inOrder.verify(mockDelegate).setWantClientAuth(true);
    }

    @Test
    void setWantClientAuth_delegateStateAfterCall_true() {
        // Stub the delegate to return true after the call
        when(mockDelegate.getWantClientAuth()).thenReturn(true);
        // when
        configurableSocket.setWantClientAuth(true);
        // then
        assertTrue(mockDelegate.getWantClientAuth(), "Delegate should report want-client-auth = true after invocation");
    }

    @Test
    void setWantClientAuth_delegateStateAfterCall_false() {
        // Stub the delegate to return false after the call
        when(mockDelegate.getWantClientAuth()).thenReturn(false);
        // when
        configurableSocket.setWantClientAuth(false);
        // then
        assertFalse(mockDelegate.getWantClientAuth(), "Delegate should report want-client-auth = false after invocation");
    }

    @Test
    void setWantClientAuth_delegateNull_throwsNPE() {
        // Given a wrapper with a null delegate
        SSLConfigurableServerSocket socketWithNullDelegate = new SSLConfigurableServerSocket(null);
        // When & Then: NullPointerException must be thrown
        assertThrows(NullPointerException.class, () -> socketWithNullDelegate.setWantClientAuth(true), "Calling setWantClientAuth on a null delegate should throw NPE");
    }

    @Test
    void setWantClientAuth_delegateThrowsIllegalArgumentException() {
        // Arrange: delegate throws IllegalArgumentException for false
        doThrow(new IllegalArgumentException("illegal argument")).when(mockDelegate).setWantClientAuth(false);
        // Act & Assert
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> configurableSocket.setWantClientAuth(false));
        assertEquals("illegal argument", ex.getMessage());
    }

    @Test
    void setWantClientAuth_delegateThrowsIllegalStateException() {
        // Arrange: delegate throws IllegalStateException for true
        doThrow(new IllegalStateException("illegal state")).when(mockDelegate).setWantClientAuth(true);
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> configurableSocket.setWantClientAuth(true));
        assertEquals("illegal state", ex.getMessage());
    }

    @Test
    void setWantClientAuth_delegateThrowsSecurityException() {
        // Arrange: delegate throws SecurityException for false
        doThrow(new SecurityException("security violation")).when(mockDelegate).setWantClientAuth(false);
        // Act & Assert
        SecurityException ex = assertThrows(SecurityException.class, () -> configurableSocket.setWantClientAuth(false));
        assertEquals("security violation", ex.getMessage());
    }
}
