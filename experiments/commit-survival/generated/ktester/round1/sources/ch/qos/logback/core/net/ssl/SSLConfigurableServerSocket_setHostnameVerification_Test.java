package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setHostnameVerification_Test {

    @Mock
    private SSLServerSocket // the wrapped server socket
    mockDelegate;

    // class under test
    private SSLConfigurableServerSocket subject;

    /**
     * Initialise a fresh test fixture before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initialises @Mock fields, we just need the wrapper.
        subject = new SSLConfigurableServerSocket(mockDelegate);
    }

    /**
     * Verify that no unexpected interactions remain after each test.
     */
    @AfterEach
    void teardownAfterEach() {
        // Ensure the mock has not been used inadvertently.
        verifyNoInteractions(mockDelegate);
    }

    /**
     * Calling setHostnameVerification(true) must be a no‑op and must not throw.
     */
    @Test
    void setHostnameVerification_true_isNoOp() {
        assertDoesNotThrow(() -> subject.setHostnameVerification(true));
        // Interaction verification is performed in @AfterEach via verifyNoInteractions.
    }

    /**
     * Calling setHostnameVerification(false) must be a no‑op and must not throw.
     */
    @Test
    void setHostnameVerification_false_isNoOp() {
        assertDoesNotThrow(() -> subject.setHostnameVerification(false));
        // Interaction verification is performed in @AfterEach via verifyNoInteractions.
    }

    /**
     * Invoking the method twice (true then false) must still be a no‑op and must not
     * throw any exception. This verifies that repeated calls have no side‑effects.
     */
    @Test
    void setHostnameVerification_twice_isNoOp() {
        assertDoesNotThrow(() -> {
            subject.setHostnameVerification(true);
            subject.setHostnameVerification(false);
        });
        // No interactions with the delegate are expected; verified after each test.
    }
}
