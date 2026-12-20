package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setEnabledCipherSuites_Test {

    /**
     * Mocked SSLSocket that will receive the delegated call.
     */
    @Mock
    private SSLSocket mockDelegate;

    /**
     * Instance under test.
     */
    private SSLConfigurableSocket socket;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked delegate.
        socket = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination.
        reset(mockDelegate);
    }

    private static Stream<Arguments> validNonEmptyCipherSuitesProvider() {
        // Cast to Object to avoid var‑args flattening by Arguments.of(...)
        return Stream.of(Arguments.of((Object) new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" }));
    }

    private static Stream<Arguments> unsupportedCipherSuitesProvider() {
        return Stream.of(Arguments.of((Object) new String[] { "TLS_FAKE_UNSUPPORTED_CIPHER" }), Arguments.of((Object) new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_FAKE_UNSUPPORTED_CIPHER" }));
    }

    private static Stream<Arguments> arrayWithNullElementProvider() {
        return Stream.of(Arguments.of((Object) new String[] { null }), Arguments.of((Object) new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", null, "TLS_RSA_WITH_AES_256_CBC_SHA" }));
    }

    @Test
    void setEnabledCipherSuites_delegatesToDelegate() {
        // GIVEN
        String[] expectedSuites = new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        // WHEN
        socket.setEnabledCipherSuites(expectedSuites);
        // THEN
        // Verify that the delegate's method was called exactly once with the same array reference.
        verify(mockDelegate, times(1)).setEnabledCipherSuites(expectedSuites);
    }

    @Test
    void setEnabledCipherSuites_withEmptyArray_delegatesCorrectly() {
        // GIVEN
        String[] emptySuites = new String[0];
        // WHEN
        socket.setEnabledCipherSuites(emptySuites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(emptySuites);
    }

    @Test
    void setEnabledCipherSuites_withNullArray_delegatesNull() {
        // GIVEN
        String[] nullSuites = null;
        // WHEN
        socket.setEnabledCipherSuites(nullSuites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(nullSuites);
    }

    /**
     * Verify that a non‑empty array of supported cipher suites is forwarded
     * unchanged to the delegate.
     */
    @ParameterizedTest(name = "Valid non‑empty cipher suites: {0}")
    @MethodSource("validNonEmptyCipherSuitesProvider")
    void setEnabledCipherSuites_validNonEmpty_delegates(String[] suites) {
        // WHEN
        socket.setEnabledCipherSuites(suites);
        // THEN – the delegate receives the exact same array reference.
        verify(mockDelegate, times(1)).setEnabledCipherSuites(suites);
    }

    /**
     * Verify that an empty array is also delegated without alteration.
     */
    @Test
    void setEnabledCipherSuites_emptyArray_delegates() {
        // GIVEN
        String[] emptySuites = new String[0];
        // WHEN
        socket.setEnabledCipherSuites(emptySuites);
        // THEN
        verify(mockDelegate, times(1)).setEnabledCipherSuites(emptySuites);
    }

    @Test
    void setEnabledCipherSuites_nullArray_throwsIllegalArgumentException() {
        // GIVEN
        String[] nullSuites = null;
        doThrow(new IllegalArgumentException("Cipher suites cannot be null")).when(mockDelegate).setEnabledCipherSuites(nullSuites);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> socket.setEnabledCipherSuites(nullSuites), "Expected IllegalArgumentException for null cipher suite array");
        verify(mockDelegate, times(1)).setEnabledCipherSuites(nullSuites);
    }

    @ParameterizedTest(name = "Unsupported cipher suites: {0}")
    @MethodSource("unsupportedCipherSuitesProvider")
    void setEnabledCipherSuites_unsupportedThrows(String[] suites) {
        // GIVEN – configure the mock to throw for the supplied array
        doThrow(new IllegalArgumentException("Unsupported cipher suite")).when(mockDelegate).setEnabledCipherSuites(suites);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> socket.setEnabledCipherSuites(suites), "Expected IllegalArgumentException for unsupported cipher suites");
        verify(mockDelegate, times(1)).setEnabledCipherSuites(suites);
    }

    @ParameterizedTest(name = "Array containing null element: {0}")
    @MethodSource("arrayWithNullElementProvider")
    void setEnabledCipherSuites_arrayWithNullElement_throws(String[] suites) {
        // GIVEN – mock throws when the array contains a null entry
        doThrow(new IllegalArgumentException("Cipher suite array contains null")).when(mockDelegate).setEnabledCipherSuites(suites);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> socket.setEnabledCipherSuites(suites), "Expected IllegalArgumentException for array with null element");
        verify(mockDelegate, times(1)).setEnabledCipherSuites(suites);
    }
}
