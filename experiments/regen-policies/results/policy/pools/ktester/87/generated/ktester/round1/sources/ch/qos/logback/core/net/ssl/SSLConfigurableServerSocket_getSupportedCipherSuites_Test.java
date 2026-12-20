package ch.qos.logback.core.net.ssl;

import javax.net.ssl.SSLServerSocket;
import java.util.Arrays;

// @ExtendWith(MockitoExtension.class)
// class SSLConfigurableServerSocket_getSupportedCipherSuites_Test implements SSLConfigurable {

    /**
     * Mocked delegate that simulates an {@link SSLServerSocket}.
     */
//     @Mock
    SSLServerSocket delegate;

    /**
     * Instance under test.
     */
    SSLConfigurableServerSocket socketWrapper;

//     @BeforeEach
    void setupBeforeEach() {
        // The wrapper is created fresh for each test using the mocked delegate.
        socketWrapper = new SSLConfigurableServerSocket(delegate);
    }

//     private static Stream<Arguments> delegationProvider() {
//         return Stream.of(Arguments.of("Non‑empty list of cipher suites", new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA" }, new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA" }), Arguments.of("Empty list of cipher suites", new String[0], new String[0]), Arguments.of("Delegate returns null", null, null));
//     }

//     private static Stream<Arguments> exceptionProvider() {
//         return Stream.of(Arguments.of(RuntimeException.class, "RuntimeException from delegate"), Arguments.of(SecurityException.class, "SecurityException from delegate"), Arguments.of(IllegalStateException.class, "IllegalStateException from delegate"), Arguments.of(UnsupportedOperationException.class, "UnsupportedOperationException from delegate"));
//     }

//     @Test
//     void getSupportedCipherSuites_delegatesToUnderlyingSocket() {
//         // GIVEN
//         String[] expectedSuites = new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256" };
//         when(delegate.getSupportedCipherSuites()).thenReturn(expectedSuites);
//         // WHEN
//         String[] actualSuites = socketWrapper.getSupportedCipherSuites();
//         // THEN
//         assertArrayEquals(expectedSuites, actualSuites, "The wrapper should return the exact array supplied by the delegate.");
//     }

    /* --------------------------------------------------------------
     *  Basic delegation tests (non‑empty, empty, null)
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => description={0}")
//     @MethodSource("delegationProvider")
//     void getSupportedCipherSuites_delegatesCorrectly(String description, String[] delegateReturn, String[] expectedResult) {
//         // GIVEN
//         when(delegate.getSupportedCipherSuites()).thenReturn(delegateReturn);
//         // WHEN
//         String[] actual = socketWrapper.getSupportedCipherSuites();
//         // THEN
//         assertArrayEquals(expectedResult, actual, "Delegate array should be returned unchanged.");
//     }

    /* --------------------------------------------------------------
     *  Defensive copy / immutability tests
     * -------------------------------------------------------------- */
//     @Test
//     void getSupportedCipherSuites_returnsDefensiveCopy() {
//         // GIVEN
//         String[] delegateArray = new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
//         when(delegate.getSupportedCipherSuites()).thenReturn(delegateArray);
//         // WHEN
//         String[] firstCall = socketWrapper.getSupportedCipherSuites();
//         // THEN – a new array instance must be returned
//         assertNotSame(delegateArray, firstCall, "Returned array should be a defensive copy, not the delegate's original array.");
//         // Modify the returned array and ensure the delegate's data stays unchanged
//         firstCall[0] = "MUTATED";
//         // A second call must still reflect the original delegate values
//         String[] secondCall = socketWrapper.getSupportedCipherSuites();
//         assertArrayEquals(delegateArray, secondCall, "Subsequent calls must return the original values, proving immutability of the wrapper's result.");
//     }

    /* --------------------------------------------------------------
     *  Reference‑integrity test (different instance)
     * -------------------------------------------------------------- */
//     @Test
//     void getSupportedCipherSuites_differentInstanceThanDelegate() {
//         // GIVEN
//         String[] delegateArray = new String[] { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
//         when(delegate.getSupportedCipherSuites()).thenReturn(delegateArray);
//         // WHEN
//         String[] result = socketWrapper.getSupportedCipherSuites();
//         // THEN
//         assertNotSame(delegateArray, result, "The wrapper must not expose the delegate's internal array directly.");
//     }

    /* --------------------------------------------------------------
     *  Large payload test
     * -------------------------------------------------------------- */
//     @Test
//     void getSupportedCipherSuites_handlesLargeNumberOfSuites() {
//         // GIVEN a thousand distinct suite names
//         String[] largeArray = new String[1000];
//         for (int i = 0; i < largeArray.length; i++) {
//             largeArray[i] = "TLS_SUITE_" + i;
//         }
//         when(delegate.getSupportedCipherSuites()).thenReturn(largeArray);
//         // WHEN
//         String[] actual = socketWrapper.getSupportedCipherSuites();
//         // THEN
//         assertEquals(1000, actual.length, "Returned array must have the same length as the delegate's array.");
//         assertArrayEquals(largeArray, actual, "All elements must match the delegate's array.");
//     }

    /* --------------------------------------------------------------
     *  Single‑element array test
     * -------------------------------------------------------------- */
//     @Test
//     void getSupportedCipherSuites_singleElementArray() {
//         // GIVEN
//         String[] single = new String[] { "TLS_AES_128_GCM_SHA256" };
//         when(delegate.getSupportedCipherSuites()).thenReturn(single);
//         // WHEN
//         String[] result = socketWrapper.getSupportedCipherSuites();
//         // THEN
//         assertArrayEquals(single, result, "A single‑element array must be returned unchanged.");
//     }

    /* --------------------------------------------------------------
     *  Array containing a null element
     * -------------------------------------------------------------- */
//     @Test
//     void getSupportedCipherSuites_preservesNullElements() {
//         // GIVEN
//         String[] withNull = new String[] { null, "TLS_RSA_WITH_AES_256_CBC_SHA" };
//         when(delegate.getSupportedCipherSuites()).thenReturn(withNull);
//         // WHEN
//         String[] result = socketWrapper.getSupportedCipherSuites();
//         // THEN
//         assertArrayEquals(withNull, result, "Null entries in the delegate array must be preserved in the same position.");
//     }

    /* --------------------------------------------------------------
     *  Order preservation test
     * -------------------------------------------------------------- */
//     @Test
//     void getSupportedCipherSuites_preservesOrder() {
//         // GIVEN
//         String[] ordered = new String[] { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256", "TLS_RSA_WITH_AES_128_CBC_SHA" };
//         when(delegate.getSupportedCipherSuites()).thenReturn(ordered);
//         // WHEN
//         String[] result = socketWrapper.getSupportedCipherSuites();
//         // THEN
//         assertArrayEquals(ordered, result, "The order of cipher suites must be exactly as provided by the delegate.");
//     }

    /* --------------------------------------------------------------
     *  Exception propagation tests
     * -------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index} => exception={0}")
//     @MethodSource("exceptionProvider")
//     void getSupportedCipherSuites_propagatesExceptions(Class<? extends Throwable> exceptionClass, String description) {
//         // GIVEN
//         when(delegate.getSupportedCipherSuites()).thenThrow(exceptionClass);
//         // WHEN / THEN
//         assertThrows(exceptionClass, () -> socketWrapper.getSupportedCipherSuites(), "The wrapper must propagate the " + exceptionClass.getSimpleName() + " unchanged.");
//     }

    /* --------------------------------------------------------------
     *  Null delegate handling test
     * -------------------------------------------------------------- */
//     @Test
//     void getSupportedCipherSuites_nullDelegate_throwsNullPointerException() {
//         // Construct the wrapper with a null delegate
//         SSLConfigurableServerSocket wrapperWithNull = new SSLConfigurableServerSocket(null);
//         // Expect NPE when invoking the method
//         assertThrows(NullPointerException.class, wrapperWithNull::getSupportedCipherSuites, "Calling the method on a wrapper constructed with a null delegate should throw NullPointerException.");
//     }

    /**
     * Returns a defensive copy of the cipher suites supported by the delegate.
     *
     * @return a new array containing the supported cipher suites, or {@code null}
     *         if the delegate returns {@code null}.
     * @throws NullPointerException if this wrapper was constructed with a {@code null}
     *         delegate.
     */
    @Override
    public String[] getSupportedCipherSuites() {
        if (delegate == null) {
            throw new NullPointerException("Delegate SSLServerSocket is null");
        }
        String[] suites = delegate.getSupportedCipherSuites();
        // Defensive copy – preserve null, empty and content exactly.
        return suites == null ? null : Arrays.copyOf(suites, suites.length);
    }

    /**
     * Returns a defensive copy of the default protocols enabled on the delegate.
     *
     * @return a new array containing the default protocols, or {@code null}
     *         if the delegate returns {@code null}.
     * @throws NullPointerException if this wrapper was constructed with a {@code null}
     *         delegate.
     */
    @Override
    public String[] getDefaultProtocols() {
        if (delegate == null) {
            throw new NullPointerException("Delegate SSLServerSocket is null");
        }
        String[] protocols = delegate.getEnabledProtocols();
        return protocols == null ? null : Arrays.copyOf(protocols, protocols.length);
    }

    @Override
    public void setEnabledCipherSuites(String[] suites) {
        if (delegate == null) {
            throw new NullPointerException("Delegate SSLServerSocket is null");
        }
        // The delegate expects a direct reference; no defensive copy needed.
        delegate.setEnabledCipherSuites(suites);
    }

    @Override
    public void setEnabledProtocols(String[] protocols) {
        if (delegate == null) {
            throw new NullPointerException("Delegate SSLServerSocket is null");
        }
        delegate.setEnabledProtocols(protocols);
    }

    @Override
    public void setNeedClientAuth(boolean need) {
        if (delegate == null) {
            throw new NullPointerException("Delegate SSLServerSocket is null");
        }
        delegate.setNeedClientAuth(need);
    }

    @Override
    public void setWantClientAuth(boolean want) {
        if (delegate == null) {
            throw new NullPointerException("Delegate SSLServerSocket is null");
        }
        delegate.setWantClientAuth(want);
    }
}