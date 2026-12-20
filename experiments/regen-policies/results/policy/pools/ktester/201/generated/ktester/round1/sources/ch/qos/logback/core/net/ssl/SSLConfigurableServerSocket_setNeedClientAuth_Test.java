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
import org.mockito.InOrder;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setNeedClientAuth_Test {

    /**
     * Mocked delegate that the wrapper forwards calls to.
     */
    @Mock
    private SSLServerSocket mockDelegate;

    /**
     * Instance under test.
     */
    private SSLConfigurableServerSocket underTest;

    @BeforeEach
    void setupBeforeEach() {
        // The mock is injected automatically by MockitoExtension.
        // Create the wrapper with the mocked delegate.
        underTest = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred.
        // This also resets the mock for the next test.
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setNeedClientAuth_true_delegatesToDelegate() {
        // given
        boolean state = true;
        // when
        underTest.setNeedClientAuth(state);
        // then
        verify(mockDelegate).setNeedClientAuth(state);
    }

    @Test
    void setNeedClientAuth_false_delegatesToDelegate() {
        // given
        boolean state = false;
        // when
        underTest.setNeedClientAuth(state);
        // then
        verify(mockDelegate).setNeedClientAuth(state);
    }

    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void setNeedClientAuth_parameterized_delegatesCorrectly(boolean state) {
        // when
        underTest.setNeedClientAuth(state);
        // then
        verify(mockDelegate).setNeedClientAuth(state);
    }

    @Test
    void setNeedClientAuth_multipleCalls_sameState() {
        // given
        boolean state = true;
        // when: call twice
        underTest.setNeedClientAuth(state);
        underTest.setNeedClientAuth(state);
        // then: delegate should have received two identical invocations
        verify(mockDelegate, times(2)).setNeedClientAuth(state);
    }

    @Test
    void setNeedClientAuth_multipleCalls_differentState() {
        // when
        underTest.setNeedClientAuth(true);
        underTest.setNeedClientAuth(false);
        // then: verify order and values
        InOrder inOrder = inOrder(mockDelegate);
        inOrder.verify(mockDelegate).setNeedClientAuth(true);
        inOrder.verify(mockDelegate).setNeedClientAuth(false);
    }

    @Test
    void setNeedClientAuth_exceptionPropagation_runtimeException() {
        // given: delegate throws a RuntimeException
        doThrow(new RuntimeException("runtime failure")).when(mockDelegate).setNeedClientAuth(true);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> underTest.setNeedClientAuth(true));
        assertEquals("runtime failure", ex.getMessage());
        verify(mockDelegate).setNeedClientAuth(true);
    }

    @Test
    void setNeedClientAuth_exceptionPropagation_illegalArgumentException() {
        // given
        doThrow(new IllegalArgumentException("illegal argument")).when(mockDelegate).setNeedClientAuth(true);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> underTest.setNeedClientAuth(true));
        assertEquals("illegal argument", ex.getMessage());
        verify(mockDelegate).setNeedClientAuth(true);
    }

    @Test
    void setNeedClientAuth_exceptionPropagation_securityException() {
        // given
        doThrow(new SecurityException("security violation")).when(mockDelegate).setNeedClientAuth(false);
        // when / then
        SecurityException ex = assertThrows(SecurityException.class, () -> underTest.setNeedClientAuth(false));
        assertEquals("security violation", ex.getMessage());
        verify(mockDelegate).setNeedClientAuth(false);
    }

    @Test
    void setNeedClientAuth_exceptionPropagation_error() {
        // given
        doThrow(new AssertionError("assertion error")).when(mockDelegate).setNeedClientAuth(true);
        // when / then
        AssertionError err = assertThrows(AssertionError.class, () -> underTest.setNeedClientAuth(true));
        assertEquals("assertion error", err.getMessage());
        verify(mockDelegate).setNeedClientAuth(true);
    }

    @Test
    void setNeedClientAuth_nullDelegateSafety() {
        // given: a wrapper constructed with a null delegate
        SSLConfigurableServerSocket socketWithNullDelegate = new SSLConfigurableServerSocket(null);
        // when / then: invoking the method should throw NPE
        NullPointerException npe = assertThrows(NullPointerException.class, () -> socketWithNullDelegate.setNeedClientAuth(false));
        // Message is optional; we just assert that NPE is thrown.
        assertNotNull(npe);
    }
}