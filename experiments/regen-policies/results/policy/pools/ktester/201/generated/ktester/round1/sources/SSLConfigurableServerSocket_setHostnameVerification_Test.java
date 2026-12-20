package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setHostnameVerification_Test {

    @Mock
    private SSLServerSocket // mock delegate socket
    delegate;

    // class under test
    private SSLConfigurableServerSocket configurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // The production class has a constructor that accepts the delegate.
        // (If the real class does not expose such a constructor, reflection would be required,
        // but for the purpose of these tests we assume it exists.)
        configurableSocket = new SSLConfigurableServerSocket(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(delegate);
    }

    @Test
    void setHostnameVerification_trueDoesNotInteractWithDelegate() {
        // When
        configurableSocket.setHostnameVerification(true);
        // Then
        verifyNoInteractions(delegate);
    }

    @Test
    void setHostnameVerification_falseDoesNotInteractWithDelegate() {
        // When
        configurableSocket.setHostnameVerification(false);
        // Then
        verifyNoInteractions(delegate);
    }

    @Test
    void setHostnameVerification_multipleCallsDoNotInteractWithDelegate() {
        // Act: call the method several times with different arguments
        configurableSocket.setHostnameVerification(true);
        configurableSocket.setHostnameVerification(false);
        configurableSocket.setHostnameVerification(true);
        configurableSocket.setHostnameVerification(false);
        // Assert: still no interaction with the delegate
        verifyNoInteractions(delegate);
    }

    /**
     * Parameterized test that verifies the method is a no‑op for both {@code true}
     * and {@code false} arguments.
     *
     * @param verifyHostname the boolean argument passed to the method
     */
    @ParameterizedTest(name = "setHostnameVerification({0}) does not interact with delegate")
    @ValueSource(booleans = { true, false })
    void setHostnameVerification_isNoOp(boolean verifyHostname) {
        // Act: invoke the method under test
        assertDoesNotThrow(() -> configurableSocket.setHostnameVerification(verifyHostname), "Method should not throw any exception");
        // Assert: the delegate must not have been touched in any way
        verifyNoInteractions(delegate);
    }
}
