package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLServerSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_getDefaultCipherSuites_Test {

    /**
     * Mocked delegate that the wrapper will forward calls to.
     */
    @Mock
    private SSLServerSocket mockDelegate;

    /**
     * Instance under test.
     */
    private SSLConfigurableServerSocket underTest;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the wrapper with the mocked SSLServerSocket.
        underTest = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        clearInvocations(mockDelegate);
    }

    private static Stream<Arguments> provideNormalAndEdgeCases() {
        return Stream.of(arguments("Typical non‑empty list", new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA" }, new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA" }), arguments("Empty array", new String[] {}, new String[] {}), arguments("Single‑element array", new String[] { "TLS_AES_128_GCM_SHA256" }, new String[] { "TLS_AES_128_GCM_SHA256" }), arguments("Duplicate entries preserved", new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" }, new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" }), arguments("Order preservation", new String[] { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA" }, new String[] { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA" }), arguments("Array containing null element", new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", null, "TLS_RSA_WITH_AES_256_CBC_SHA" }, new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", null, "TLS_RSA_WITH_AES_256_CBC_SHA" }), arguments("Delegate returns null (defensive case)", null, null));
    }

    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(arguments("RuntimeException – access denied", new RuntimeException("access denied")), arguments("IllegalArgumentException – invalid cipher suite", new IllegalArgumentException("invalid cipher suite")), arguments("IllegalStateException – socket closed", new IllegalStateException("socket closed")), arguments("SecurityException – access denied", new SecurityException("access denied")));
    }

    @Test
    @DisplayName("getDefaultCipherSuites() should return the delegate's enabled cipher suites")
    void getDefaultCipherSuites_delegatesToDelegate() {
        // GIVEN
        String[] expectedCipherSuites = { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(expectedCipherSuites);
        // WHEN
        String[] actualCipherSuites = underTest.getDefaultCipherSuites();
        // THEN
        assertArrayEquals(expectedCipherSuites, actualCipherSuites, "The returned cipher suites should match those provided by the delegate");
        verify(mockDelegate, times(1)).getEnabledCipherSuites();
    }

    /**
     * Various normal and edge‑case inputs where the delegate returns an array.
     * The test verifies that the wrapper returns exactly the same array
     * (including order, duplicates and possible {@code null} elements).
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNormalAndEdgeCases")
    @DisplayName("Normal and edge cases – delegate returns array")
    void getDefaultCipherSuites_variousArrays(String description, String[] delegateReturn, String[] expected) {
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(delegateReturn);
        String[] actual = underTest.getDefaultCipherSuites();
        assertArrayEquals(expected, actual, "Returned array should match the delegate's array for case: " + description);
        verify(mockDelegate, times(1)).getEnabledCipherSuites();
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideExceptionScenarios")
    @DisplayName("Exception propagation – delegate throws")
    void getDefaultCipherSuites_exceptionPropagation(String description, RuntimeException toThrow) {
        when(mockDelegate.getEnabledCipherSuites()).thenThrow(toThrow);
        RuntimeException thrown = assertThrows(toThrow.getClass(), () -> underTest.getDefaultCipherSuites(), "Exception should propagate unchanged for case: " + description);
        assertEquals(toThrow.getMessage(), thrown.getMessage(), "Exception message should be preserved for case: " + description);
        verify(mockDelegate, times(1)).getEnabledCipherSuites();
    }

    @Test
    @DisplayName("Immutability – modifications to returned array do not affect subsequent calls")
    void getDefaultCipherSuites_returnedArrayImmutability() {
        // Mock returns a fresh copy on each invocation to simulate SSLServerSocket behaviour.
        when(mockDelegate.getEnabledCipherSuites()).thenAnswer(invocation -> new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA" });
        // First call – obtain the array.
        String[] first = underTest.getDefaultCipherSuites();
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA", first[0]);
        // Mutate the returned array.
        first[0] = "MODIFIED";
        // Second call – should still receive the original value because the delegate supplies a new copy.
        String[] second = underTest.getDefaultCipherSuites();
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA", second[0], "Subsequent call must not be affected by mutation of the previously returned array");
    }

    @Test
    @DisplayName("Snapshot immutability – delegate array mutated after call does not affect earlier snapshot")
    void getDefaultCipherSuites_snapshotImmutability() {
        // Simulate a mutable internal representation inside the delegate.
        List<String> internal = new ArrayList<>(Arrays.asList("TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA"));
        when(mockDelegate.getEnabledCipherSuites()).thenAnswer(invocation -> internal.toArray(new String[0]));
        // First call captures a snapshot.
        String[] snapshot = underTest.getDefaultCipherSuites();
        assertArrayEquals(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" }, snapshot);
        // Mutate the delegate's internal list.
        internal.set(0, "TLS_MODIFIED");
        // Second call reflects the mutated delegate state.
        String[] afterMutation = underTest.getDefaultCipherSuites();
        assertArrayEquals(new String[] { "TLS_MODIFIED", "TLS_RSA_WITH_AES_256_CBC_SHA" }, afterMutation);
        // The original snapshot must remain unchanged.
        assertArrayEquals(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" }, snapshot, "The array returned from the first call must remain unchanged even if the delegate mutates later");
    }

    @Test
    @DisplayName("Stress test – large number of cipher suites (>=100) preserved")
    void getDefaultCipherSuites_largeArrayStress() {
        // Build a large array of distinct suite names.
        String[] largeArray = new String[120];
        for (int i = 0; i < largeArray.length; i++) {
            largeArray[i] = "TLS_SUITE_" + i;
        }
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(largeArray);
        String[] result = underTest.getDefaultCipherSuites();
        assertEquals(largeArray.length, result.length, "Result length must match the large input array");
        assertArrayEquals(largeArray, result, "All elements and order must be preserved for the large array");
        verify(mockDelegate, times(1)).getEnabledCipherSuites();
    }

    @Test
    @DisplayName("Constructor with null delegate – calling method throws NullPointerException")
    void constructor_nullDelegate_NullPointerException() {
        SSLConfigurableServerSocket socketWithNull = new SSLConfigurableServerSocket(null);
        assertThrows(NullPointerException.class, socketWithNull::getDefaultCipherSuites, "Calling getDefaultCipherSuites on a wrapper with a null delegate should throw NPE");
    }
}