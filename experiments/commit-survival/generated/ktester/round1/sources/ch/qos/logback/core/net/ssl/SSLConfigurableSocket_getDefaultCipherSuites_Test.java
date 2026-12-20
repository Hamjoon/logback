package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import javax.net.ssl.SSLSocket;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getDefaultCipherSuites_Test {

    /**
     * Mocked SSLSocket that will be wrapped by the class under test.
     */
    private SSLSocket mockDelegate;

    /**
     * Instance of the class under test.
     */
    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // The mock is created automatically by MockitoExtension.
        // Create a fresh instance of the class under test for each test,
        // using the mock created by Mockito.
        sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to ensure a clean state for the next test.
        // (MockitoExtension already resets mocks, but we do it explicitly for clarity.)
        reset(mockDelegate);
    }

    /**
     * Provides test data for normal, empty, single, large and duplicate
     * cipher‑suite arrays.
     */
    private static Stream<Arguments> cipherSuiteProvider() {
        return Stream.of(// Normal behaviour – two typical suites
        Arguments.of(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA" }, "When the underlying SSLSocket is configured with two enabled cipher suites, getDefaultCipherSuites() should return exactly those suites in the same order."), // Empty array
        Arguments.of(new String[0], "When the underlying SSLSocket reports no enabled cipher suites (empty array), getDefaultCipherSuites() should return an empty array."), // Single suite
        Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256" }, "When the underlying SSLSocket is configured with exactly one enabled cipher suite, getDefaultCipherSuites() should return an array containing that single suite."), // Large number of suites
        Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256", "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_DHE_RSA_WITH_AES_128_CBC_SHA", "TLS_DHE_DSS_WITH_AES_256_CBC_SHA" }, "When the underlying SSLSocket reports a long list of enabled cipher suites, getDefaultCipherSuites() should return the full list preserving order."), // Duplicate entries
        Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_128_GCM_SHA256" }, "If the underlying SSLSocket (mocked) returns duplicate entries, getDefaultCipherSuites() should return them as‑is without deduplication."));
    }

    @Test
    void getDefaultCipherSuites_returnsDelegateEnabledCipherSuites() {
        // GIVEN
        String[] expectedCipherSuites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(expectedCipherSuites);
        // WHEN
        String[] actualCipherSuites = sslConfigurableSocket.getDefaultCipherSuites();
        // THEN
        assertArrayEquals(expectedCipherSuites, actualCipherSuites, "The returned cipher suites should match those provided by the delegate.");
        verify(mockDelegate, times(1)).getEnabledCipherSuites();
    }

    @Test
    void getDefaultCipherSuites_returnsEmptyArrayWhenDelegateReturnsEmpty() {
        // GIVEN
        String[] emptyArray = new String[0];
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(emptyArray);
        // WHEN
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        // THEN
        assertArrayEquals(emptyArray, result, "An empty array from the delegate should be propagated unchanged.");
        verify(mockDelegate, times(1)).getEnabledCipherSuites();
    }

    @Test
    void getDefaultCipherSuites_returnsNullWhenDelegateReturnsNull() {
        // GIVEN
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(null);
        // WHEN
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        // THEN
        assertNull(result, "A null return from the delegate should be propagated as null.");
        verify(mockDelegate, times(1)).getEnabledCipherSuites();
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("cipherSuiteProvider")
    void getDefaultCipherSuites_variousReturnValues(String[] delegateResult, String description) {
        // GIVEN
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(delegateResult);
        // WHEN
        String[] actual = sslConfigurableSocket.getDefaultCipherSuites();
        // THEN
        assertArrayEquals(delegateResult, actual, description);
        verify(mockDelegate, times(1)).getEnabledCipherSuites();
    }

    @Test
    void getDefaultCipherSuites_propagatesIllegalStateException() {
        // GIVEN
        when(mockDelegate.getEnabledCipherSuites()).thenThrow(new IllegalStateException("illegal state"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> sslConfigurableSocket.getDefaultCipherSuites(), "IllegalStateException should propagate unchanged.");
        assertEquals("illegal state", ex.getMessage());
    }

    @Test
    void getDefaultCipherSuites_propagatesSecurityException() {
        // GIVEN
        when(mockDelegate.getEnabledCipherSuites()).thenThrow(new SecurityException("no permission"));
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> sslConfigurableSocket.getDefaultCipherSuites(), "SecurityException should propagate unchanged.");
        assertEquals("no permission", ex.getMessage());
    }

    @Test
    void getDefaultCipherSuites_propagatesIllegalArgumentException() {
        // GIVEN
        when(mockDelegate.getEnabledCipherSuites()).thenThrow(new IllegalArgumentException("bad argument"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.getDefaultCipherSuites(), "IllegalArgumentException should propagate unchanged.");
        assertEquals("bad argument", ex.getMessage());
    }

    @Test
    void getDefaultCipherSuites_propagatesUnsupportedOperationException() {
        // GIVEN
        when(mockDelegate.getEnabledCipherSuites()).thenThrow(new UnsupportedOperationException("unsupported"));
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, () -> sslConfigurableSocket.getDefaultCipherSuites(), "UnsupportedOperationException should propagate unchanged.");
        assertEquals("unsupported", ex.getMessage());
    }

    @Test
    void getDefaultCipherSuites_throwsNullPointerExceptionWhenDelegateIsNull() {
        // GIVEN: construct the socket with a null delegate
        SSLConfigurableSocket socketWithNullDelegate = new SSLConfigurableSocket(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, socketWithNullDelegate::getDefaultCipherSuites, "Calling getDefaultCipherSuites() on a socket with a null delegate should throw NullPointerException.");
    }
}
