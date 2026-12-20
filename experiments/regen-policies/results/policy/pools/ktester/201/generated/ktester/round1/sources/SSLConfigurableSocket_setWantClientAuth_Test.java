package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setWantClientAuth_Test {

    // Mocked delegate socket
    private SSLSocket mockDelegate;

    // Instance under test
    private SSLConfigurableSocket sslConfigurableSocket;

    /* --------------------------------------------------------------
     *  Null delegate scenarios – expect NullPointerException
     * -------------------------------------------------------------- */
    @Nested
    @DisplayName("When the internal SSLSocket delegate is null")
    class NullDelegateTests {

        @BeforeEach
        void makeDelegateNull() throws Exception {
            // Construct the object with a non‑null mock first.
            sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
            // Then replace the private final field with null via reflection.
            Field delegateField = SSLConfigurableSocket.class.getDeclaredField("delegate");
            delegateField.setAccessible(true);
            delegateField.set(sslConfigurableSocket, null);
        }

        @ParameterizedTest(name = "setWantClientAuth({0}) → NPE")
        @CsvSource({ "true", "false" })
        @DisplayName("Calling setWantClientAuth on a null delegate throws NPE")
        void setWantClientAuth_nullDelegate_throwsNPE(boolean state) {
            assertThrows(NullPointerException.class, () -> sslConfigurableSocket.setWantClientAuth(state), "Expected NullPointerException when delegate is null");
        }
    }

    /* --------------------------------------------------------------
     *  Exception propagation tests
     * -------------------------------------------------------------- */
    @Nested
    @DisplayName("Exception propagation from the delegate")
    class ExceptionPropagationTests {

        @Test
        @DisplayName("RuntimeException thrown by delegate propagates unchanged")
        void delegateThrowsRuntimeException() {
            // Arrange – delegate throws a RuntimeException for true.
            doThrow(new RuntimeException("delegate failure")).when(mockDelegate).setWantClientAuth(true);
            // Act & Assert
            RuntimeException ex = assertThrows(RuntimeException.class, () -> sslConfigurableSocket.setWantClientAuth(true));
            assertEquals("delegate failure", ex.getMessage());
        }

        @Test
        @DisplayName("IllegalArgumentException thrown by delegate propagates unchanged")
        void delegateThrowsIllegalArgumentException() {
            // Arrange – delegate throws IllegalArgumentException for false.
            doThrow(new IllegalArgumentException("illegal state")).when(mockDelegate).setWantClientAuth(false);
            // Act & Assert
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setWantClientAuth(false));
            assertEquals("illegal state", ex.getMessage());
        }

        @Test
        @DisplayName("IllegalStateException thrown by delegate propagates unchanged")
        void delegateThrowsIllegalStateException() {
            // Arrange – delegate throws IllegalStateException for true.
            doThrow(new IllegalStateException("socket closed")).when(mockDelegate).setWantClientAuth(true);
            // Act & Assert
            IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sslConfigurableSocket.setWantClientAuth(true));
            assertEquals("socket closed", ex.getMessage());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock for each test to avoid cross‑test interference
        mockDelegate = mock(SSLSocket.class);
        sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to clear any recorded interactions
        reset(mockDelegate);
    }

    @Test
    @DisplayName("setWantClientAuth(true) should delegate to SSLSocket")
    void setWantClientAuth_true_delegates() {
        // Given
        boolean wantAuth = true;
        // When
        sslConfigurableSocket.setWantClientAuth(wantAuth);
        // Then
        verify(mockDelegate, times(1)).setWantClientAuth(wantAuth);
    }

    @Test
    @DisplayName("setWantClientAuth(false) should delegate to SSLSocket")
    void setWantClientAuth_false_delegates() {
        // Given
        boolean wantAuth = false;
        // When
        sslConfigurableSocket.setWantClientAuth(wantAuth);
        // Then
        verify(mockDelegate, times(1)).setWantClientAuth(wantAuth);
    }

    /* --------------------------------------------------------------
     *  Simple delegation tests (true / false) – parameterized version
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "setWantClientAuth({0}) should delegate exactly once")
    @CsvSource({ "true", "false" })
    @DisplayName("setWantClientAuth delegates the call with the supplied boolean")
    void setWantClientAuth_delegates(boolean state) {
        // When
        sslConfigurableSocket.setWantClientAuth(state);
        // Then – verify exactly one invocation with the same argument.
        verify(mockDelegate, times(1)).setWantClientAuth(state);
    }

    /* --------------------------------------------------------------
     *  Repeated invocation test
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Repeated setWantClientAuth(true) calls are all delegated")
    void setWantClientAuth_true_multipleInvocations() {
        // Call the method twice with the same value.
        sslConfigurableSocket.setWantClientAuth(true);
        sslConfigurableSocket.setWantClientAuth(true);
        // Verify that the delegate received two separate calls.
        verify(mockDelegate, times(2)).setWantClientAuth(true);
    }

    /* --------------------------------------------------------------
     *  State switching test (true → false)
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("Switching from true to false correctly forwards each value")
    void setWantClientAuth_switchTrueToFalse() {
        // First call with true.
        sslConfigurableSocket.setWantClientAuth(true);
        // Then call with false.
        sslConfigurableSocket.setWantClientAuth(false);
        // Verify each call was made exactly once with the appropriate argument.
        InOrder inOrder = inOrder(mockDelegate);
        inOrder.verify(mockDelegate).setWantClientAuth(true);
        inOrder.verify(mockDelegate).setWantClientAuth(false);
    }
}
