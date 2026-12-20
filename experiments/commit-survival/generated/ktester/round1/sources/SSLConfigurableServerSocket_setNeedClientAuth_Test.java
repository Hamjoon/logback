package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setNeedClientAuth_Test {

    @Mock
    private SSLServerSocket mockDelegate;

    private SSLConfigurableServerSocket sslConfigurableServerSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the mock (handled by @Mock + MockitoExtension) and the class under test.
        sslConfigurableServerSocket = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep each test isolated.
        clearInvocations(mockDelegate);
    }

    @Test
    void setNeedClientAuth_true_delegatesCall() {
        // given
        boolean needAuth = true;
        // when
        sslConfigurableServerSocket.setNeedClientAuth(needAuth);
        // then
        verify(mockDelegate, times(1)).setNeedClientAuth(needAuth);
    }

    @Test
    void setNeedClientAuth_false_delegatesCall() {
        // given
        boolean needAuth = false;
        // when
        sslConfigurableServerSocket.setNeedClientAuth(needAuth);
        // then
        verify(mockDelegate, times(1)).setNeedClientAuth(needAuth);
    }

    /* -------------------------------------------------------------
     *  Null‑delegate edge case
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "setNeedClientAuth({0}) with null delegate throws NPE")
    @CsvSource({ "true", "false" })
    void setNeedClientAuth_nullDelegate_throwsNullPointerException(boolean state) {
        // Create an instance whose internal delegate is null.
        SSLConfigurableServerSocket socketWithNullDelegate = new SSLConfigurableServerSocket(null);
        // The method should throw a NullPointerException when it tries to
        // invoke the delegate.
        assertThrows(NullPointerException.class, () -> socketWithNullDelegate.setNeedClientAuth(state));
    }

    /* -------------------------------------------------------------
     *  Delegate‑thrown exception propagation
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "setNeedClientAuth({0}) propagates IllegalArgumentException")
    @CsvSource({ "true", "false" })
    void setNeedClientAuth_delegateThrows_propagatesIllegalArgumentException(boolean state) {
        // Arrange: make the mock delegate throw IllegalArgumentException for any
        // boolean argument.
        doThrow(new IllegalArgumentException("invalid state")).when(mockDelegate).setNeedClientAuth(state);
        // Act & Assert: the exception must be propagated unchanged.
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> sslConfigurableServerSocket.setNeedClientAuth(state));
        assertEquals("invalid state", thrown.getMessage());
    }
}
