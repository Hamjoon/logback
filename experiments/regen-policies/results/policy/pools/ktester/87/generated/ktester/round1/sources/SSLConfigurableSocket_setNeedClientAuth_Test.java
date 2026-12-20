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

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setNeedClientAuth_Test {

    /**
     * Mocked SSLSocket that will be wrapped by the class under test.
     */
    @Mock
    private SSLSocket mockDelegate;

    /**
     * Instance of the class under test.
     */
    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito will inject the mock into this field because of the @Mock annotation.
        // Initialise the class under test with the mocked delegate.
        sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions have occurred.
        // This helps ensure the test only covers the intended method call.
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setNeedClientAuth_true_delegatesToSocket() {
        // Given
        boolean needAuth = true;
        // When
        sslConfigurableSocket.setNeedClientAuth(needAuth);
        // Then
        verify(mockDelegate, times(1)).setNeedClientAuth(needAuth);
    }

    @Test
    void setNeedClientAuth_false_delegatesToSocket() {
        // Given
        boolean needAuth = false;
        // When
        sslConfigurableSocket.setNeedClientAuth(needAuth);
        // Then
        verify(mockDelegate, times(1)).setNeedClientAuth(needAuth);
    }

    @ParameterizedTest(name = "setNeedClientAuth({0}) forwards the flag to the delegate")
    @ValueSource(booleans = { true, false })
    void setNeedClientAuth_delegatesCorrectly(boolean needAuth) {
        // When
        sslConfigurableSocket.setNeedClientAuth(needAuth);
        // Then
        verify(mockDelegate, times(1)).setNeedClientAuth(needAuth);
    }

    @Test
    void setNeedClientAuth_multipleCalls_preservesOrder() {
        // Given a sequence of boolean values
        boolean[] sequence = { true, false, true };
        // When: invoke the method three times with the above values
        for (boolean state : sequence) {
            sslConfigurableSocket.setNeedClientAuth(state);
        }
        // Then: verify that the delegate received the calls in the exact order
        InOrder inOrder = inOrder(mockDelegate);
        for (boolean state : sequence) {
            inOrder.verify(mockDelegate, times(1)).setNeedClientAuth(state);
        }
        // No further interactions
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setNeedClientAuth_whenDelegateThrowsIllegalArgumentException_propagatesIt() {
        // Arrange: configure the mock to throw IllegalArgumentException for any boolean
        doThrow(new IllegalArgumentException("invalid argument")).when(mockDelegate).setNeedClientAuth(anyBoolean());
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.setNeedClientAuth(true), "Expected IllegalArgumentException to be propagated");
        assertEquals("invalid argument", thrown.getMessage());
        // Verify the interaction that caused the exception
        verify(mockDelegate, times(1)).setNeedClientAuth(true);
    }

    @Test
    void setNeedClientAuth_whenDelegateThrowsIllegalStateException_propagatesIt() {
        // Arrange
        doThrow(new IllegalStateException("socket not connected")).when(mockDelegate).setNeedClientAuth(anyBoolean());
        // Act & Assert
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> sslConfigurableSocket.setNeedClientAuth(true), "Expected IllegalStateException to be propagated");
        assertEquals("socket not connected", thrown.getMessage());
        verify(mockDelegate, times(1)).setNeedClientAuth(true);
    }

    @Test
    void setNeedClientAuth_whenDelegateThrowsSecurityException_propagatesIt() {
        // Arrange
        doThrow(new SecurityException("operation denied")).when(mockDelegate).setNeedClientAuth(anyBoolean());
        // Act & Assert
        SecurityException thrown = assertThrows(SecurityException.class, () -> sslConfigurableSocket.setNeedClientAuth(false), "Expected SecurityException to be propagated");
        assertEquals("operation denied", thrown.getMessage());
        verify(mockDelegate, times(1)).setNeedClientAuth(false);
    }

    @Test
    void setNeedClientAuth_whenDelegateThrowsRuntimeException_propagatesIt() {
        // Arrange
        doThrow(new RuntimeException("unexpected runtime")).when(mockDelegate).setNeedClientAuth(anyBoolean());
        // Act & Assert
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> sslConfigurableSocket.setNeedClientAuth(true), "Expected RuntimeException to be propagated");
        assertEquals("unexpected runtime", thrown.getMessage());
        verify(mockDelegate, times(1)).setNeedClientAuth(true);
    }
}
