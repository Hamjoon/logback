package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import javax.net.ssl.SSLSocket;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getSupportedCipherSuites_Test {

    @Mock
    private SSLSocket // mocked SSLSocket used as delegate
    mockDelegate;

    // instance under test
    private SSLConfigurableSocket socket;

    // for closing MockitoAnnotations
    private AutoCloseable mocks;

    /**
     * Executed before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required for @Mock fields when not using @InjectMocks)
        mocks = MockitoAnnotations.openMocks(this);
        // Create the wrapper with the mocked delegate
        socket = new SSLConfigurableSocket(mockDelegate);
    }

    /**
     * Executed after each test method.
     */
    @AfterEach
    void teardownAfterEach() throws Exception {
        // Verify that no unexpected interactions happened with the mock.
        verifyNoMoreInteractions(mockDelegate);
        // Release Mockito resources.
        mocks.close();
    }

    /**
     * Supplies the various arrays that the mocked {@link SSLSocket} should return.
     * Each argument consists of:
     * <ul>
     *   <li>a textual description (used as the test name)</li>
     *   <li>the value the mock should return</li>
     *   <li>the expected value the wrapper should return</li>
     * </ul>
     */
    private static Stream<Arguments> provideDelegateCipherSuites() {
        return Stream.of(Arguments.of("Typical non‑empty list of cipher suites", new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }, new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }), Arguments.of("Empty array (no supported cipher suites)", new String[0], new String[0]), Arguments.of("Delegate returns null (no defensive copy performed)", null, null), Arguments.of("Larger list (three entries)", new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256" }, new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256" }), Arguments.of("Array containing duplicate cipher suite names", new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_128_GCM_SHA256" }, new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_128_GCM_SHA256" }), Arguments.of("Array with an empty string element", new String[] { "", "TLS_AES_128_GCM_SHA256" }, new String[] { "", "TLS_AES_128_GCM_SHA256" }), Arguments.of("Array that includes a null element", new String[] { null, "TLS_AES_128_GCM_SHA256" }, new String[] { null, "TLS_AES_128_GCM_SHA256" }));
    }

    /**
     * Verify that {@code getSupportedCipherSuites()} delegates to the underlying {@link SSLSocket}
     * and returns exactly the array provided by the delegate.
     */
    @Test
    void shouldReturnDelegateSupportedCipherSuites() {
        // GIVEN
        String[] expectedSuites = new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(expectedSuites);
        // WHEN
        String[] actualSuites = socket.getSupportedCipherSuites();
        // THEN
        assertArrayEquals(expectedSuites, actualSuites, "The returned cipher suites should match those supplied by the delegate");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    /**
     * Verify that {@code getSupportedCipherSuites()} forwards the exact array
     * returned by the delegate, handling typical, empty, null and special‑value
     * arrays.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideDelegateCipherSuites")
    void shouldDelegateSupportedCipherSuites(String description, String[] delegateReturn, String[] expected) {
        // GIVEN
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(delegateReturn);
        // WHEN
        String[] actual = socket.getSupportedCipherSuites();
        // THEN
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertArrayEquals(expected, actual, description);
        }
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    /**
     * The wrapper should return the exact same array instance that the delegate
     * provides. Re‑invoking the method must yield the same reference.
     */
    @Test
    void shouldReturnSameArrayInstanceOnRepeatedCalls() {
        // GIVEN
        String[] suiteArray = new String[] { "TLS_AES_128_GCM_SHA256" };
        // Ensure the mock returns the *same* instance on each call
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(suiteArray);
        // WHEN
        String[] firstCall = socket.getSupportedCipherSuites();
        String[] secondCall = socket.getSupportedCipherSuites();
        // THEN
        assertSame(firstCall, secondCall, "Both calls should return the exact same array instance");
        verify(mockDelegate, times(2)).getSupportedCipherSuites();
    }

    /**
     * Because the wrapper returns the delegate's internal array directly,
     * modifications to the returned array must be reflected on subsequent calls.
     */
    @Test
    void shouldReflectModificationsToReturnedArray() {
        // GIVEN
        String[] suiteArray = new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        when(mockDelegate.getSupportedCipherSuites()).thenReturn(suiteArray);
        // WHEN – first retrieval and mutation
        String[] first = socket.getSupportedCipherSuites();
        first[0] = "MODIFIED_SUITE";
        // THEN – second retrieval sees the mutation
        String[] second = socket.getSupportedCipherSuites();
        assertSame(first, second, "The array instance should be identical across calls");
        assertEquals("MODIFIED_SUITE", second[0], "Modification of the returned array must be visible on subsequent calls");
        verify(mockDelegate, times(2)).getSupportedCipherSuites();
    }

    /**
     * If the underlying {@link SSLSocket} throws a {@link RuntimeException},
     * the wrapper must not catch it.
     */
    @Test
    void shouldPropagateRuntimeExceptionFromDelegate() {
        // GIVEN
        RuntimeException runtimeEx = new RuntimeException("delegate failure");
        when(mockDelegate.getSupportedCipherSuites()).thenThrow(runtimeEx);
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, socket::getSupportedCipherSuites, "RuntimeException should propagate unchanged");
        assertSame(runtimeEx, thrown, "The exact exception instance should be propagated");
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    /**
     * If the underlying {@link SSLSocket} throws a {@link SecurityException},
     * the wrapper must let it propagate.
     */
    @Test
    void shouldPropagateSecurityExceptionFromDelegate() {
        // GIVEN
        SecurityException secEx = new SecurityException("security violation");
        when(mockDelegate.getSupportedCipherSuites()).thenThrow(secEx);
        // WHEN / THEN
        SecurityException thrown = assertThrows(SecurityException.class, socket::getSupportedCipherSuites, "SecurityException should propagate unchanged");
        assertSame(secEx, thrown);
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    /**
     * Errors (e.g., {@link AssertionError}) must also propagate without being caught.
     */
    @Test
    void shouldPropagateErrorFromDelegate() {
        // GIVEN
        AssertionError error = new AssertionError("assertion failed");
        when(mockDelegate.getSupportedCipherSuites()).thenThrow(error);
        // WHEN / THEN
        AssertionError thrown = assertThrows(AssertionError.class, socket::getSupportedCipherSuites, "AssertionError should propagate unchanged");
        assertSame(error, thrown);
        verify(mockDelegate, times(1)).getSupportedCipherSuites();
    }

    /**
     * Constructing the wrapper with a {@code null} delegate and invoking the method
     * should result in a {@link NullPointerException}.
     */
    @Test
    void shouldThrowNullPointerExceptionWhenDelegateIsNull() {
        // GIVEN
        SSLConfigurableSocket socketWithNullDelegate = new SSLConfigurableSocket(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, socketWithNullDelegate::getSupportedCipherSuites, "Calling the method on a socket with a null delegate must throw NPE");
    }
}
