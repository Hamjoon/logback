package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import javax.net.ssl.SSLSocket;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getDefaultCipherSuites_Test {

    private SSLSocket mockDelegate;

    private SSLConfigurableSocket sslConfigurableSocket;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock SSLSocket and the class under test.
        mockDelegate = mock(SSLSocket.class);
        sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference.
        clearInvocations(mockDelegate);
    }

    private static Stream<String[]> provideCipherSuiteArrays() {
        return Stream.of(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }, new String[] { "TLS_CHACHA20_POLY1305_SHA256" }, new String[] { "TLS_AES_256_GCM_SHA384", "TLS_AES_128_GCM_SHA256", "TLS_CHACHA20_POLY1305_SHA256" }, // empty array case – already tested but included for completeness
        new String[0]);
    }

    @Test
    void getDefaultCipherSuites_returnsDelegateEnabledCipherSuites() {
        // given: the delegate returns a known array of cipher suites
        String[] expectedSuites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(expectedSuites);
        // when: the method under test is invoked
        String[] actualSuites = sslConfigurableSocket.getDefaultCipherSuites();
        // then: the result should be exactly what the delegate provided
        assertArrayEquals(expectedSuites, actualSuites, "The returned cipher suites should match the delegate's enabled cipher suites");
        // Verify that the delegate method was called exactly once
        verify(mockDelegate, times(1)).getEnabledCipherSuites();
    }

    /* --------------------------------------------------------------
     *  Edge case – empty cipher suites
     * -------------------------------------------------------------- */
    @Test
    void getDefaultCipherSuites_returnsEmptyArrayWhenDelegateHasNone() {
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(new String[0]);
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        assertNotNull(result, "Result must not be null");
        assertEquals(0, result.length, "Result should be an empty array");
        verify(mockDelegate).getEnabledCipherSuites();
    }

    /* --------------------------------------------------------------
     *  Defensive case – delegate returns null
     * -------------------------------------------------------------- */
    @Test
    void getDefaultCipherSuites_propagatesNullPointerExceptionWhenDelegateReturnsNull() {
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(null);
        assertThrows(NullPointerException.class, () -> sslConfigurableSocket.getDefaultCipherSuites(), "Method should propagate NullPointerException when delegate returns null");
        verify(mockDelegate).getEnabledCipherSuites();
    }

    /* --------------------------------------------------------------
     *  Exception propagation – delegate throws IllegalArgumentException
     * -------------------------------------------------------------- */
    @Test
    void getDefaultCipherSuites_propagatesIllegalArgumentExceptionFromDelegate() {
        when(mockDelegate.getEnabledCipherSuites()).thenThrow(new IllegalArgumentException("bad arg"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.getDefaultCipherSuites(), "Method must let IllegalArgumentException propagate");
        assertEquals("bad arg", ex.getMessage());
        verify(mockDelegate).getEnabledCipherSuites();
    }

    /* --------------------------------------------------------------
     *  Reference integrity – same array instance is returned
     * -------------------------------------------------------------- */
    @Test
    void getDefaultCipherSuites_returnsExactReferenceFromDelegate() {
        String[] delegateArray = new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(delegateArray);
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        assertSame(delegateArray, result, "Returned array must be the exact same instance as delegate's");
        // Mutate the returned array and verify the delegate sees the change (since it's the same object)
        result[0] = "MUTATED";
        assertEquals("MUTATED", delegateArray[0], "Mutation of returned array must affect delegate's view");
    }

    /* --------------------------------------------------------------
     *  Single cipher suite
     * -------------------------------------------------------------- */
    @Test
    void getDefaultCipherSuites_singleCipherSuite() {
        String[] single = new String[] { "TLS_CHACHA20_POLY1305_SHA256" };
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(single);
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        assertArrayEquals(single, result);
    }

    /* --------------------------------------------------------------
     *  Preserve order of cipher suites
     * -------------------------------------------------------------- */
    @Test
    void getDefaultCipherSuites_preservesOrder() {
        String[] ordered = new String[] { "TLS_AES_256_GCM_SHA384", "TLS_AES_128_GCM_SHA256", "TLS_CHACHA20_POLY1305_SHA256" };
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(ordered);
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        assertArrayEquals(ordered, result, "Order of cipher suites must be preserved");
    }

    /* --------------------------------------------------------------
     *  Multiple calls return same reference
     * -------------------------------------------------------------- */
    @Test
    void getDefaultCipherSuites_multipleCallsReturnSameReference() {
        String[] array = new String[] { "TLS_AES_128_GCM_SHA256" };
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(array);
        String[] first = sslConfigurableSocket.getDefaultCipherSuites();
        String[] second = sslConfigurableSocket.getDefaultCipherSuites();
        assertSame(first, second, "Subsequent calls must return the identical array reference");
    }

    /* --------------------------------------------------------------
     *  Dynamic update reflection (setEnabledCipherSuites)
     * -------------------------------------------------------------- */
    @Test
    void getDefaultCipherSuites_reflectsUpdatesAfterSetEnabledCipherSuites() {
        String[] initial = new String[] { "TLS_AES_128_GCM_SHA256" };
        String[] updated = new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
        // First call returns the initial array, second call returns the updated array.
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(initial, updated);
        // First retrieval – should see the initial state.
        assertArrayEquals(initial, sslConfigurableSocket.getDefaultCipherSuites());
        // Simulate a client changing the enabled suites via the wrapper.
        sslConfigurableSocket.setEnabledCipherSuites(updated);
        // The wrapper forwards to the delegate; we don't need to verify the forward here.
        // Second retrieval – must see the updated state.
        assertArrayEquals(updated, sslConfigurableSocket.getDefaultCipherSuites());
    }

    /* --------------------------------------------------------------
     *  Delegate returns array containing a null element
     * -------------------------------------------------------------- */
    @Test
    void getDefaultCipherSuites_preservesNullElementInArray() {
        String[] withNull = new String[] { "TLS_AES_128_GCM_SHA256", null, "TLS_AES_256_GCM_SHA384" };
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(withNull);
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        assertArrayEquals(withNull, result, "Array containing null must be returned unchanged");
    }

    /* --------------------------------------------------------------
     *  Delegate returns array with empty string entries
     * -------------------------------------------------------------- */
    @Test
    void getDefaultCipherSuites_preservesEmptyStringEntries() {
        String[] withEmpty = new String[] { "", "TLS_AES_128_GCM_SHA256" };
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(withEmpty);
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        assertArrayEquals(withEmpty, result, "Empty string entries must be preserved");
    }

    /* --------------------------------------------------------------
     *  Null delegate field – constructor receives null
     * -------------------------------------------------------------- */
    @Test
    void getDefaultCipherSuites_throwsNPEWhenDelegateIsNull() {
        SSLConfigurableSocket socketWithNullDelegate = new SSLConfigurableSocket(null);
        assertThrows(NullPointerException.class, socketWithNullDelegate::getDefaultCipherSuites, "Calling the method on a socket with a null delegate must throw NPE");
    }

    /* --------------------------------------------------------------
     *  Parameterized test covering several normal arrays (reuse)
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => suites={0}")
    @MethodSource("provideCipherSuiteArrays")
    void getDefaultCipherSuites_parameterizedNormalCases(String[] suites) {
        when(mockDelegate.getEnabledCipherSuites()).thenReturn(suites);
        String[] result = sslConfigurableSocket.getDefaultCipherSuites();
        assertArrayEquals(suites, result);
    }
}
