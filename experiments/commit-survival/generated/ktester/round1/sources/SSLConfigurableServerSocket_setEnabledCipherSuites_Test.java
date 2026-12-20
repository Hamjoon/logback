package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
// <-- added import
import org.mockito.ArgumentMatcher;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setEnabledCipherSuites_Test {

    @Mock
    private SSLServerSocket mockDelegate;

    private SSLConfigurableServerSocket sslConfigurableServerSocket;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor simply stores the delegate, so we can safely inject the mock.
        sslConfigurableServerSocket = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep each test isolated.
        reset(mockDelegate);
    }

    /**
     * Provides normal test cases (including empty array, duplicate entries,
     * large collection and successive calls).
     */
    private static Stream<Arguments> normalInputProvider() {
        return Stream.of(Arguments.of("Normal non‑empty array of supported suites", new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }), Arguments.of("Empty array should be forwarded unchanged", new String[0]), Arguments.of("Array containing duplicate suite names", new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_128_GCM_SHA256" }), Arguments.of("Large array of supported suites (stress test)", new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256", "TLS_AES_128_CCM_SHA256", "TLS_AES_128_CCM_8_SHA256" }));
    }

    /**
     * Provides all cases that are expected to result in an IllegalArgumentException.
     */
    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(Arguments.of("Array with unsupported suite name", new String[] { "UNSUPPORTED_SUITE" }), Arguments.of("Array mixing supported and unsupported suite", new String[] { "TLS_AES_128_GCM_SHA256", "UNSUPPORTED_SUITE" }), Arguments.of("Array containing an empty string", new String[] { "" }), Arguments.of("Array containing whitespace‑only string", new String[] { "   " }), Arguments.of("Array containing lower‑case suite name (case‑sensitive)", new String[] { "tls_aes_128_gcm_sha256" }), Arguments.of("Array mixing valid suite with whitespace‑only entry", new String[] { "TLS_AES_128_GCM_SHA256", " " }), Arguments.of("Array containing a null element", new String[] { "TLS_AES_128_GCM_SHA256", null }));
    }

    /**
     * Helper matcher that checks array reference equality. Because the test data
     * creates a fresh array for each invocation, we can safely compare by reference.
     * This keeps the matcher simple and deterministic.
     */
    private static ArgumentMatcher<String[]> matchesArray(String[] expected) {
        return actual -> actual == expected;
    }

    @Test
    void setEnabledCipherSuites_delegatesCallWithGivenArray() {
        // GIVEN
        String[] suites = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA" };
        // WHEN
        sslConfigurableServerSocket.setEnabledCipherSuites(suites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(suites);
    }

    @Test
    void setEnabledCipherSuites_delegatesCallWithEmptyArray() {
        // GIVEN
        String[] empty = new String[0];
        // WHEN
        sslConfigurableServerSocket.setEnabledCipherSuites(empty);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(empty);
    }

    @Test
    void setEnabledCipherSuites_delegatesCallWithNull() {
        // GIVEN
        String[] nullArray = null;
        // WHEN
        sslConfigurableServerSocket.setEnabledCipherSuites(nullArray);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(nullArray);
    }

    /**
     * Verify that a variety of valid inputs are passed unchanged to the delegate.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalInputProvider")
    void setEnabledCipherSuites_delegatesCorrectly(String description, String[] suites) {
        // WHEN
        sslConfigurableServerSocket.setEnabledCipherSuites(suites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(suites);
    }

    /**
     * Special test that calls the method twice with different arrays to ensure
     * each invocation is independent.
     */
    @Test
    void setEnabledCipherSuites_multipleCallsEachForwarded() {
        String[] first = { "TLS_AES_128_GCM_SHA256" };
        String[] second = { "TLS_AES_256_GCM_SHA384" };
        // first call
        sslConfigurableServerSocket.setEnabledCipherSuites(first);
        verify(mockDelegate, times(1)).setEnabledCipherSuites(first);
        // reset mock to verify the second call independently
        reset(mockDelegate);
        // second call
        sslConfigurableServerSocket.setEnabledCipherSuites(second);
        verify(mockDelegate, times(1)).setEnabledCipherSuites(second);
    }

    /**
     * Verify that a {@code null} argument is propagated as a {@link NullPointerException}
     * from the delegate.
     */
    @Test
    void setEnabledCipherSuites_nullArray_propagatesNullPointerException() {
        // Arrange: delegate throws NPE when called with null
        doThrow(new NullPointerException("null array")).when(mockDelegate).setEnabledCipherSuites(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> sslConfigurableServerSocket.setEnabledCipherSuites(null));
    }

    /**
     * Parameterized test for inputs that should cause the delegate to throw
     * {@link IllegalArgumentException}. The mock is configured to throw the exception
     * when the supplied array contains the offending value.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("illegalArgumentProvider")
    void setEnabledCipherSuites_illegalArgumentPropagated(String description, String[] suites) {
        // Arrange: delegate throws IllegalArgumentException for the given array
        doThrow(new IllegalArgumentException("invalid suite")).when(mockDelegate).setEnabledCipherSuites(argThat(matchesArray(suites)));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> sslConfigurableServerSocket.setEnabledCipherSuites(suites));
    }
}
