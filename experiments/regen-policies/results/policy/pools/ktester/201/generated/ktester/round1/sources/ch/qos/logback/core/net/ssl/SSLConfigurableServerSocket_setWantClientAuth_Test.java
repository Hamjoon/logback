package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import javax.net.ssl.SSLServerSocket;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setWantClientAuth_Test {

    /**
     * Mocked delegate that the wrapper will forward calls to.
     */
    @Mock
    private SSLServerSocket mockDelegate;

    /**
     * Instance under test.
     */
    private SSLConfigurableServerSocket wrapper;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us (annotated with @Mock).
        // Initialise the wrapper with the mocked delegate.
        wrapper = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions have occurred.
        // This helps ensure the test only exercises the intended method.
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setWantClientAuth_true_delegatesToDelegate() {
        // Given
        boolean wantAuth = true;
        // When
        wrapper.setWantClientAuth(wantAuth);
        // Then
        verify(mockDelegate, times(1)).setWantClientAuth(wantAuth);
    }

    @Test
    void setWantClientAuth_false_delegatesToDelegate() {
        // Given
        boolean wantAuth = false;
        // When
        wrapper.setWantClientAuth(wantAuth);
        // Then
        verify(mockDelegate, times(1)).setWantClientAuth(wantAuth);
    }

    /**
     * Parameterized test covering the normal scenarios:
     * <ul>
     *   <li>state = true</li>
     *   <li>state = false</li>
     * </ul>
     * The wrapper must forward the exact boolean value to the delegate and
     * must not throw any exception.
     */
    @ParameterizedTest(name = "setWantClientAuth({0}) should delegate once")
    @CsvSource({ "true", "false" })
    void setWantClientAuth_delegatesCorrectly(boolean state) {
        // When
        wrapper.setWantClientAuth(state);
        // Then
        verify(mockDelegate, times(1)).setWantClientAuth(state);
    }

    /**
     * When the underlying {@link SSLServerSocket} throws a {@link RuntimeException}
     * (e.g., {@link IllegalStateException}), the wrapper must not swallow it.
     * The same exception should be propagated to the caller.
     */
    @Test
    void setWantClientAuth_delegateThrowsRuntimeException_propagates() {
        // Arrange: make the delegate throw an IllegalStateException for true
        doThrow(new IllegalStateException("delegate failure")).when(mockDelegate).setWantClientAuth(true);
        // Act & Assert: the exception should be propagated unchanged
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> wrapper.setWantClientAuth(true));
        assertEquals("delegate failure", thrown.getMessage());
        // Verify that the delegate was invoked exactly once with the true value
        verify(mockDelegate, times(1)).setWantClientAuth(true);
    }
}