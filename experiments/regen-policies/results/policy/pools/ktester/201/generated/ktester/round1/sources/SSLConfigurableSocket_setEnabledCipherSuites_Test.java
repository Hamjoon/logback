package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setEnabledCipherSuites_Test {

    // ---------------------------------------------------------------------
    @Mock
    private SSLSocket // mocked SSLSocket
    delegate;

    // class under test
    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initialises the @Mock fields, we just need
        // to create the object under test.
        sslConfigurableSocket = new SSLConfigurableSocket(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(delegate);
    }

    /**
     * Valid inputs – the delegate should be invoked with the exact array.
     */
    private static Stream<Arguments> validCipherSuitesProvider() {
        return Stream.of(// typical non‑empty array
        Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }, "typical non‑empty array"), // empty array
        Arguments.of(new String[0], "empty array"), // duplicate entries – allowed by the SSLSocket API
        Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_128_GCM_SHA256" }, "array with duplicate entries"), // large array with repetitions
        Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256", "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256" }, "relatively large array with repetitions"));
    }

    /**
     * Invalid inputs – the delegate is expected to throw the given exception.
     */
    private static Stream<Arguments> invalidCipherSuitesProvider() {
        return Stream.of(// null reference – SSLSocket throws NullPointerException
        Arguments.of(null, NullPointerException.class, "null reference"), // unsupported suite – SSLSocket throws IllegalArgumentException
        Arguments.of(new String[] { "UNSUPPORTED_CIPHER_SUITE" }, IllegalArgumentException.class, "unsupported suite"), // array containing a null element
        Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", null }, IllegalArgumentException.class, "null element inside array"), // empty string element
        Arguments.of(new String[] { "" }, IllegalArgumentException.class, "empty string element"), // whitespace‑only string element
        Arguments.of(new String[] { "   " }, IllegalArgumentException.class, "whitespace‑only element"), // mix of valid and empty string
        Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", "" }, IllegalArgumentException.class, "valid suite mixed with empty string"), // leading whitespace – considered invalid
        Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", " TLS_AES_128_GCM_SHA256" }, IllegalArgumentException.class, "suite with leading whitespace"), // case‑sensitive mismatch
        Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", "tls_aes_128_gcm_sha256" }, IllegalArgumentException.class, "case‑mismatched suite"));
    }

    @Test
    void givenValidCipherSuites_whenSetEnabledCipherSuites_thenDelegateIsInvoked() {
        // given
        String[] suites = { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        // when
        sslConfigurableSocket.setEnabledCipherSuites(suites);
        // then
        verify(delegate, times(1)).setEnabledCipherSuites(suites);
    }

    @Test
    void givenEmptyCipherSuites_whenSetEnabledCipherSuites_thenDelegateIsInvokedWithEmptyArray() {
        // given
        String[] emptySuites = new String[0];
        // when
        sslConfigurableSocket.setEnabledCipherSuites(emptySuites);
        // then
        verify(delegate, times(1)).setEnabledCipherSuites(emptySuites);
    }

    @Test
    void givenNullCipherSuites_whenSetEnabledCipherSuites_thenDelegateReceivesNull() {
        // given
        String[] nullSuites = null;
        // when
        sslConfigurableSocket.setEnabledCipherSuites(nullSuites);
        // then
        verify(delegate, times(1)).setEnabledCipherSuites(nullSuites);
    }

    @ParameterizedTest(name = "Invalid input ({2})")
    @MethodSource("invalidCipherSuitesProvider")
    void givenInvalidCipherSuites_whenSetEnabledCipherSuites_thenExceptionPropagates(String[] suites, Class<? extends Throwable> expectedException, String description)throws Exception {
        // Arrange – make the mock behave like a real SSLSocket for the given argument
        if (suites == null) {
            // null argument – SSLSocket throws NPE
            doThrow(new NullPointerException("suites is null")).when(delegate).setEnabledCipherSuites(isNull());
        } else {
            // any non‑null array – throw the expected exception
            doThrow(expectedException.getDeclaredConstructor(String.class).newInstance("invalid cipher suite")).when(delegate).setEnabledCipherSuites(eq(suites));
        }
        // Act & Assert – the wrapper must propagate the exception
        Throwable thrown = assertThrows(expectedException, () -> sslConfigurableSocket.setEnabledCipherSuites(suites), "Expected " + expectedException.getSimpleName() + " for input: " + description);
        // Verify that the delegate was indeed called with the supplied array
        if (suites == null) {
            verify(delegate, times(1)).setEnabledCipherSuites(isNull());
        } else {
            verify(delegate, times(1)).setEnabledCipherSuites(eq(suites));
        }
        // Optional: sanity‑check the exception message (not required but helpful)
        assertNotNull(thrown.getMessage());
    }
}