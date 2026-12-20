package ch.qos.logback.core.net.ssl;

import javax.net.ssl.SSLServerSocket;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_getSupportedCipherSuites_Test {

    @Mock
    private SSLServerSocket // Mockito will initialise this mock
    mockDelegate;

    private SSLConfigurableServerSocket configurableSocket;

    /**
     * The underlying {@link SSLServerSocket} that does the real work.
     */
//     private final SSLServerSocket delegate;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked delegate
        configurableSocket = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests
        reset(mockDelegate);
        configurableSocket = null;
    }

    /**
     * Returns the cipher suites supported by the underlying socket.
     *
     * <p>The delegate may return {@code null} or an empty array. In all cases we
     * return a fresh copy (or {@code null}) so that modifications to the
     * returned array do not affect subsequent calls.</p>
     *
     * @return a new array containing the supported cipher suites, or {@code null}
     *         if the delegate returns {@code null}.
     * @throws NullPointerException if this wrapper was constructed with a
     *         {@code null} delegate.
     */
    public String[] getSupportedCipherSuites() {
        // The delegate itself may be null – let the NPE surface as required
        // by the test {@code testGetSupportedCipherSuites_NullDelegate}.
        String[] suites = delegate.getSupportedCipherSuites();
        // Return a defensive copy; cloning handles both {@code null} and empty arrays.
        return suites == null ? null : suites.clone();
    }

    @Test
    void getSupportedCipherSuites_ShouldReturnDelegateValues() {
        // given
        String[] expectedCipherSuites = { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedCipherSuites);
        // when
        String[] actualCipherSuites = configurableSocket.getSupportedCipherSuites();
        // then
        assertArrayEquals(expectedCipherSuites, actualCipherSuites, "The cipher suites returned by SSLConfigurableServerSocket should match those from the delegate");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    @Test
    void getSupportedCipherSuites_ShouldPropagateNullFromDelegate() {
        // given
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(null);
        // when
        String[] actualCipherSuites = configurableSocket.getSupportedCipherSuites();
        // then
        assertNull(actualCipherSuites, "A null value from the delegate should be propagated unchanged");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    // -------------------------------------------------------------------------
    @Test
    void testGetSupportedCipherSuites_Normal() {
        // given
        String[] expectedCipherSuites = { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedCipherSuites);
        // when
        String[] actualCipherSuites = configurableSocket.getSupportedCipherSuites();
        // then
        assertArrayEquals(expectedCipherSuites, actualCipherSuites, "The cipher suites returned by SSLConfigurableServerSocket should match those from the delegate");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    // -------------------------------------------------------------------------
    @Test
    void testGetSupportedCipherSuites_Empty() {
        // given
        String[] emptyArray = new String[0];
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(emptyArray);
        // when
        String[] actual = configurableSocket.getSupportedCipherSuites();
        // then
        assertNotNull(actual, "Method should return a non‑null empty array");
        assertEquals(0, actual.length, "Returned array should be empty");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    // -------------------------------------------------------------------------
    @Test
    void testGetSupportedCipherSuites_DelegateException() {
        // given
        RuntimeException delegateException = new RuntimeException("delegate failure");
        when(mockDelegate.getSupportedCipherSuites()).thenThrow(delegateException);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> configurableSocket.getSupportedCipherSuites(), "The wrapper should propagate RuntimeException from the delegate");
        assertSame(delegateException, thrown, "The same exception instance should be propagated");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    // -------------------------------------------------------------------------
    @Test
    void testGetSupportedCipherSuites_ImmutableResult() {
        // given
        String[] original = new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(original);
        // first call – obtain the array that the caller receives
        String[] firstCall = configurableSocket.getSupportedCipherSuites();
        assertArrayEquals(original, firstCall, "First call should return the delegate's values");
        // mutate the returned array
        firstCall[0] = "MUTATED";
        // second call – should still return the original values, not the mutated ones
        String[] secondCall = configurableSocket.getSupportedCipherSuites();
        assertArrayEquals(original, secondCall, "Subsequent call must not be affected by modifications to the previously returned array");
        // Additionally, ensure that the two returned arrays are not the same instance
        assertNotSame(firstCall, secondCall, "Each call should return a fresh array instance (no shared mutable reference)");
        verify(mockDelegate, times(2)).getSupportedCipherSuites();
    }

    // -------------------------------------------------------------------------
    @Test
    void testGetSupportedCipherSuites_NullDelegate() {
        // Construct the wrapper with a null delegate (bypassing the @BeforeEach setup)
        SSLConfigurableServerSocket socketWithNullDelegate = new SSLConfigurableServerSocket(null);
        // Expect a NullPointerException when the method attempts to delegate the call
        assertThrows(NullPointerException.class, socketWithNullDelegate::getSupportedCipherSuites, "Calling getSupportedCipherSuites() on a wrapper with a null delegate should throw NullPointerException");
    }
}