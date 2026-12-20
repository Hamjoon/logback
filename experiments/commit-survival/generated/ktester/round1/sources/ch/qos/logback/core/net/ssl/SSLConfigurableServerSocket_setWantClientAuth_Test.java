package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setWantClientAuth_Test {

    @Mock
    SSLServerSocket delegate;

    SSLConfigurableServerSocket socket;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh wrapper for each test using the mocked delegate
        socket = new SSLConfigurableServerSocket(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions with the mock occurred
        verifyNoMoreInteractions(delegate);
    }

    @Test
    void setWantClientAuthTrue_delegatesCall() {
        // given
        boolean state = true;
        // when
        socket.setWantClientAuth(state);
        // then
        verify(delegate).setWantClientAuth(state);
    }

    @Test
    void setWantClientAuthFalse_delegatesCall() {
        // given
        boolean state = false;
        // when
        socket.setWantClientAuth(state);
        // then
        verify(delegate).setWantClientAuth(state);
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void setWantClientAuth_runtimeExceptionPropagates(boolean state) {
        // Simulate a RuntimeException from the delegate
        doThrow(new RuntimeException("delegate failure")).when(delegate).setWantClientAuth(state);
        // The wrapper must let the exception bubble up unchanged
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> socket.setWantClientAuth(state));
        assertEquals("delegate failure", thrown.getMessage());
        // Verify that the delegate was indeed called once
        verify(delegate).setWantClientAuth(state);
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void setWantClientAuth_securityExceptionPropagates(boolean state) {
        doThrow(new SecurityException("security denied")).when(delegate).setWantClientAuth(state);
        SecurityException thrown = assertThrows(SecurityException.class, () -> socket.setWantClientAuth(state));
        assertEquals("security denied", thrown.getMessage());
        verify(delegate).setWantClientAuth(state);
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void setWantClientAuth_illegalArgumentExceptionPropagates(boolean state) {
        doThrow(new IllegalArgumentException("illegal argument")).when(delegate).setWantClientAuth(state);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> socket.setWantClientAuth(state));
        assertEquals("illegal argument", thrown.getMessage());
        verify(delegate).setWantClientAuth(state);
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void setWantClientAuth_illegalStateExceptionPropagates(boolean state) {
        doThrow(new IllegalStateException("illegal state")).when(delegate).setWantClientAuth(state);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> socket.setWantClientAuth(state));
        assertEquals("illegal state", thrown.getMessage());
        verify(delegate).setWantClientAuth(state);
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void setWantClientAuth_nullDelegate_throwsNPE(boolean state) {
        // Construct the wrapper with a null delegate (bypassing the @BeforeEach setup)
        SSLConfigurableServerSocket nullDelegateSocket = new SSLConfigurableServerSocket(null);
        // Expect a NullPointerException because the method attempts to invoke
        // setWantClientAuth on a null reference.
        assertThrows(NullPointerException.class, () -> nullDelegateSocket.setWantClientAuth(state));
    }
}
