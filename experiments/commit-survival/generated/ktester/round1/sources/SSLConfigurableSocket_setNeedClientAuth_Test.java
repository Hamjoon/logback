package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.concurrent.atomic.AtomicBoolean;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setNeedClientAuth_Test {

    // The mock delegate that the SSLConfigurableSocket will wrap
    private SSLSocket delegateMock;

    // The instance under test
    private SSLConfigurableSocket configurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid interaction between tests
        delegateMock = mock(SSLSocket.class);
        // Instantiate the class under test with the mocked delegate
        configurableSocket = new SSLConfigurableSocket(delegateMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions have occurred on the mock
        // (helps to catch accidental calls)
        verifyNoMoreInteractions(delegateMock);
    }

    @Test
    void setNeedClientAuth_true_delegatesCall() {
        // given
        boolean needAuth = true;
        // when
        configurableSocket.setNeedClientAuth(needAuth);
        // then
        verify(delegateMock).setNeedClientAuth(needAuth);
    }

    @Test
    void setNeedClientAuth_false_delegatesCall() {
        // given
        boolean needAuth = false;
        // when
        configurableSocket.setNeedClientAuth(needAuth);
        // then
        verify(delegateMock).setNeedClientAuth(needAuth);
    }

    @Test
    void setNeedClientAuth_nullDelegate_throwsNPE() {
        // Construct the class under test with a null delegate
        SSLConfigurableSocket socketWithNull = new SSLConfigurableSocket(null);
        // Expect a NullPointerException when delegating the call
        assertThrows(NullPointerException.class, () -> socketWithNull.setNeedClientAuth(true));
        // No interaction with the regular mock, verifyNoMoreInteractions will succeed
    }

    @Test
    void setNeedClientAuth_true_reflectsInDelegate() {
        // Use an AtomicBoolean to mimic the internal state of the mock SSLSocket
        AtomicBoolean needAuthState = new AtomicBoolean(false);
        // Stub setNeedClientAuth to update the atomic state
        doAnswer(invocation -> {
            needAuthState.set(invocation.getArgument(0));
            return null;
        }).when(delegateMock).setNeedClientAuth(anyBoolean());
        // Stub getNeedClientAuth to return the current atomic state
        when(delegateMock.getNeedClientAuth()).thenAnswer(invocation -> needAuthState.get());
        // when
        configurableSocket.setNeedClientAuth(true);
        // then
        verify(delegateMock).setNeedClientAuth(true);
        assertTrue(delegateMock.getNeedClientAuth(), "Delegate should report needClientAuth == true after invocation");
    }

    @Test
    void setNeedClientAuth_false_reflectsInDelegate() {
        AtomicBoolean needAuthState = new AtomicBoolean(true);
        doAnswer(invocation -> {
            needAuthState.set(invocation.getArgument(0));
            return null;
        }).when(delegateMock).setNeedClientAuth(anyBoolean());
        when(delegateMock.getNeedClientAuth()).thenAnswer(invocation -> needAuthState.get());
        configurableSocket.setNeedClientAuth(false);
        verify(delegateMock).setNeedClientAuth(false);
        assertFalse(delegateMock.getNeedClientAuth(), "Delegate should report needClientAuth == false after invocation");
    }

    @Test
    void setNeedClientAuth_multipleCalls_lastStateWins() {
        AtomicBoolean needAuthState = new AtomicBoolean(false);
        doAnswer(invocation -> {
            needAuthState.set(invocation.getArgument(0));
            return null;
        }).when(delegateMock).setNeedClientAuth(anyBoolean());
        when(delegateMock.getNeedClientAuth()).thenAnswer(invocation -> needAuthState.get());
        // First call sets true
        configurableSocket.setNeedClientAuth(true);
        verify(delegateMock).setNeedClientAuth(true);
        assertTrue(needAuthState.get());
        // Second call overwrites with false
        configurableSocket.setNeedClientAuth(false);
        verify(delegateMock).setNeedClientAuth(false);
        assertFalse(needAuthState.get(), "After the second call the delegate must report needClientAuth == false");
    }

    @Test
    void setNeedClientAuth_delegateThrowsIllegalStateException_propagates() {
        // Configure the mock to throw IllegalStateException for any call
        doThrow(new IllegalStateException("illegal state")).when(delegateMock).setNeedClientAuth(anyBoolean());
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> configurableSocket.setNeedClientAuth(true));
        assertEquals("illegal state", thrown.getMessage());
        verify(delegateMock).setNeedClientAuth(true);
    }

    @Test
    void setNeedClientAuth_delegateThrowsIllegalArgumentException_propagates() {
        doThrow(new IllegalArgumentException("bad argument")).when(delegateMock).setNeedClientAuth(anyBoolean());
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> configurableSocket.setNeedClientAuth(true));
        assertEquals("bad argument", thrown.getMessage());
        verify(delegateMock).setNeedClientAuth(true);
    }

    @Test
    void setNeedClientAuth_delegateThrowsSecurityException_propagates() {
        doThrow(new SecurityException("security violation")).when(delegateMock).setNeedClientAuth(anyBoolean());
        SecurityException thrown = assertThrows(SecurityException.class, () -> configurableSocket.setNeedClientAuth(false));
        assertEquals("security violation", thrown.getMessage());
        verify(delegateMock).setNeedClientAuth(false);
    }

    @Test
    void setNeedClientAuth_delegateThrowsRuntimeException_propagates() {
        doThrow(new RuntimeException("unexpected runtime")).when(delegateMock).setNeedClientAuth(anyBoolean());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurableSocket.setNeedClientAuth(true));
        assertEquals("unexpected runtime", thrown.getMessage());
        verify(delegateMock).setNeedClientAuth(true);
    }
}
