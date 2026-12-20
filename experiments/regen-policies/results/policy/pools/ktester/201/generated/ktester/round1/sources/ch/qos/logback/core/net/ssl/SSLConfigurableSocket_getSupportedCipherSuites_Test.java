package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getSupportedCipherSuites_Test {

    private SSLSocket mockDelegate;

    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh mock and wrapper before each test.
        mockDelegate = mock(SSLSocket.class);
        sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify no unexpected interactions with the mock.
        verifyNoMoreInteractions(mockDelegate);
    }

    /**
     * Provides test data for {@link #getSupportedCipherSuites_variousInputs(String[], String[])}.
     *
     * Each argument consists of:
     * <ol>
     *   <li>the array that the mocked delegate should return, and</li>
     *   <li>the expected array returned by {@code SSLConfigurableSocket}.</li>
     * </ol>
     */
    static Stream<Arguments> cipherSuiteProvider() {
        return Stream.of(// Typical non‑empty list
        Arguments.of(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }, new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }), // Empty list
        Arguments.of(new String[] {}, new String[] {}), // Duplicate entries – the method must forward unchanged
        Arguments.of(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA" }, new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA" }));
    }

    @Test
    void getSupportedCipherSuites_returnsDelegateValues() {
        // given
        String[] expectedSuites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedSuites);
        // when
        String[] actualSuites = sslConfigurableSocket.getSupportedCipherSuites();
        // then
        assertArrayEquals(expectedSuites, actualSuites, "The returned cipher suites should match those provided by the delegate SSLSocket");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    @ParameterizedTest(name = "[{index}] delegate returns {0}")
    @MethodSource("cipherSuiteProvider")
    void getSupportedCipherSuites_variousInputs(String[] delegateReturned, String[] expected) {
        // given
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(delegateReturned);
        // when
        String[] actual = sslConfigurableSocket.getSupportedCipherSuites();
        // then
        assertArrayEquals(expected, actual, "The method should return exactly the array supplied by the delegate");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    @Test
    void getSupportedCipherSuites_returnsFreshCopyEachCall() {
        // given: delegate returns a new array on each invocation
        when(mockDelegate.getSupportedCipherSuites()).thenAnswer(invocation -> new String[] { "TLS_CHACHA20_POLY1305_SHA256" });
        // first call – capture the array and mutate it
        String[] firstCall = sslConfigurableSocket.getSupportedCipherSuites();
        assertArrayEquals(new String[] { "TLS_CHACHA20_POLY1305_SHA256" }, firstCall, "First call should return the expected suite");
        // mutate the returned array
        firstCall[0] = "MUTATED_SUITE";
        // second call – should still return the original value unaffected by the mutation
        String[] secondCall = sslConfigurableSocket.getSupportedCipherSuites();
        assertArrayEquals(new String[] { "TLS_CHACHA20_POLY1305_SHA256" }, secondCall, "Second call must return the original suite, proving the method does not expose a mutable delegate array");
        // verify interactions
        verify(mockDelegate, times(2)).getSupportedCipherSuites();
    }

    @Test
    void getSupportedCipherSuites_propagatesRuntimeException() {
        // given: delegate throws a RuntimeException
        RuntimeException thrown = new RuntimeException("delegate failure");
        when(mockDelegate.getSupportedCipherSuites()).thenThrow(thrown);
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> sslConfigurableSocket.getSupportedCipherSuites(), "The RuntimeException from the delegate should propagate unchanged");
        assertSame(thrown, ex, "The thrown exception should be the exact same instance");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    @Test
    void getSupportedCipherSuites_nullDelegate_throwsNullPointerException() {
        // construct the wrapper with a null delegate
        SSLConfigurableSocket socketWithNull = new SSLConfigurableSocket(null);
        // invoking the method should result in NPE because the delegate is null
        assertThrows(NullPointerException.class, socketWithNull::getSupportedCipherSuites, "Calling getSupportedCipherSuites on a socket with a null delegate must throw NullPointerException");
        // No interactions to verify because there is no delegate mock.
    }
}
