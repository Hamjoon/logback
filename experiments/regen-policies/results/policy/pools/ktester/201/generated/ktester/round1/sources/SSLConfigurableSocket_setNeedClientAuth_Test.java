package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setNeedClientAuth_Test {

    @Mock
    private SSLSocket // mocked SSLSocket supplied to the wrapper
    mockDelegate;

    // class under test
    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the wrapper for each test,
        // injecting the mocked SSLSocket.
        sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
    }

    @Test
    void setNeedClientAuth_true_delegatesCall() {
        // given
        boolean needAuth = true;
        // when
        sslConfigurableSocket.setNeedClientAuth(needAuth);
        // then
        verify(mockDelegate).setNeedClientAuth(needAuth);
    }

    @Test
    void setNeedClientAuth_false_delegatesCall() {
        // given
        boolean needAuth = false;
        // when
        sslConfigurableSocket.setNeedClientAuth(needAuth);
        // then
        verify(mockDelegate).setNeedClientAuth(needAuth);
    }

    /**
     * When the wrapper is constructed with a {@code null} delegate,
     * calling {@code setNeedClientAuth} must throw a {@link NullPointerException}
     * because the method dereferences the delegate.
     */
    @Test
    void setNeedClientAuth_NullDelegate_throwsNPE() {
        // given: a wrapper with a null delegate
        SSLConfigurableSocket socketWithNullDelegate = new SSLConfigurableSocket(null);
        // when/then: invoking the method should raise NPE
        assertThrows(NullPointerException.class, () -> socketWithNullDelegate.setNeedClientAuth(true), "Expected NullPointerException when delegate is null");
    }
}
