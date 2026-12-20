package ch.qos.logback.core.net.ssl;

import javax.net.ssl.SSLSocket;

// @ExtendWith(MockitoExtension.class)
// class SSLConfigurableSocket_getDefaultCipherSuites_Test implements SSLConfigurable {

    private SSLSocket mockDelegate;

    private SSLConfigurableSocket sslConfigurableSocket;

    private final SSLSocket delegate;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a mock SSLSocket and the class under test.
//         mockDelegate = mock(SSLSocket.class);
        sslConfigurableSocket = new SSLConfigurableSocket(mockDelegate);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference.
//         clearInvocations(mockDelegate);
    }

//     private static Stream<String[]> provideCipherSuiteArrays() {
//         return Stream.of(new String[] { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" }, new String[] { "TLS_CHACHA20_POLY1305_SHA256" }, new String[] { "TLS_AES_256_GCM_SHA384", "TLS_AES_128_GCM_SHA256", "TLS_CHACHA20_POLY1305_SHA256" }, new String[0]);
//     }

//     @Test
//     void getDefaultCipherSuites_returnsDelegateEnabledCipherSuites() {
//         String[] expectedSuites = { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
//         when(mockDelegate.getEnabledCipherSuites()).thenReturn(expectedSuites);
//         String[] actualSuites = sslConfigurableSocket.getDefaultCipherSuites();
//         assertArrayEquals(expectedSuites, actualSuites, "The returned cipher suites should match the delegate's enabled cipher suites");
//         verify(mockDelegate, times(1)).getEnabledCipherSuites();
//     }

//     @Test
//     void getDefaultCipherSuites_returnsEmptyArrayWhenDelegateHasNone() {
//         when(mockDelegate.getEnabledCipherSuites()).thenReturn(new String[0]);
//         String[] result = sslConfigurableSocket.getDefaultCipherSuites();
//         assertNotNull(result, "Result must not be null");
//         assertEquals(0, result.length, "Result should be an empty array");
//         verify(mockDelegate).getEnabledCipherSuites();
//     }

//     @Test
//     void getDefaultCipherSuites_propagatesNullPointerExceptionWhenDelegateReturnsNull() {
//         when(mockDelegate.getEnabledCipherSuites()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> sslConfigurableSocket.getDefaultCipherSuites(), "Method should propagate NullPointerException when delegate returns null");
//         verify(mockDelegate).getEnabledCipherSuites();
//     }

//     @Test
//     void getDefaultCipherSuites_propagatesIllegalArgumentExceptionFromDelegate() {
//         when(mockDelegate.getEnabledCipherSuites()).thenThrow(new IllegalArgumentException("bad arg"));
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> sslConfigurableSocket.getDefaultCipherSuites(), "Method must let IllegalArgumentException propagate");
//         assertEquals("bad arg", ex.getMessage());
//         verify(mockDelegate).getEnabledCipherSuites();
//     }

//     @Test
//     void getDefaultCipherSuites_returnsExactReferenceFromDelegate() {
//         String[] delegateArray = { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
//         when(mockDelegate.getEnabledCipherSuites()).thenReturn(delegateArray);
//         String[] result = sslConfigurableSocket.getDefaultCipherSuites();
//         assertSame(delegateArray, result, "Returned array must be the exact same instance as delegate's");
//         // Mutate the returned array and verify the delegate sees the change.
//         result[0] = "MUTATED";
//         assertEquals("MUTATED", delegateArray[0], "Mutation of returned array must affect delegate's view");
//     }

//     @Test
//     void getDefaultCipherSuites_singleCipherSuite() {
//         String[] single = { "TLS_CHACHA20_POLY1305_SHA256" };
//         when(mockDelegate.getEnabledCipherSuites()).thenReturn(single);
//         String[] result = sslConfigurableSocket.getDefaultCipherSuites();
//         assertArrayEquals(single, result);
//     }

//     @Test
//     void getDefaultCipherSuites_preservesOrder() {
//         String[] ordered = { "TLS_AES_256_GCM_SHA384", "TLS_AES_128_GCM_SHA256", "TLS_CHACHA20_POLY1305_SHA256" };
//         when(mockDelegate.getEnabledCipherSuites()).thenReturn(ordered);
//         String[] result = sslConfigurableSocket.getDefaultCipherSuites();
//         assertArrayEquals(ordered, result, "Order of cipher suites must be preserved");
//     }

//     @Test
//     void getDefaultCipherSuites_multipleCallsReturnSameReference() {
//         String[] array = { "TLS_AES_128_GCM_SHA256" };
//         when(mockDelegate.getEnabledCipherSuites()).thenReturn(array);
//         String[] first = sslConfigurableSocket.getDefaultCipherSuites();
//         String[] second = sslConfigurableSocket.getDefaultCipherSuites();
//         assertSame(first, second, "Subsequent calls must return the identical array reference");
//     }

//     @Test
//     void getDefaultCipherSuites_reflectsUpdatesAfterSetEnabledCipherSuites() {
//         String[] initial = { "TLS_AES_128_GCM_SHA256" };
//         String[] updated = { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384" };
//         when(mockDelegate.getEnabledCipherSuites()).thenReturn(initial, updated);
//         // First retrieval – should see the initial state.
//         assertArrayEquals(initial, sslConfigurableSocket.getDefaultCipherSuites());
//         // Simulate a client changing the enabled suites via the wrapper.
//         sslConfigurableSocket.setEnabledCipherSuites(updated);
//         // Second retrieval – must see the updated state.
//         assertArrayEquals(updated, sslConfigurableSocket.getDefaultCipherSuites());
//     }

//     @Test
//     void getDefaultCipherSuites_preservesNullElementInArray() {
//         String[] withNull = { "TLS_AES_128_GCM_SHA256", null, "TLS_AES_256_GCM_SHA384" };
//         when(mockDelegate.getEnabledCipherSuites()).thenReturn(withNull);
//         String[] result = sslConfigurableSocket.getDefaultCipherSuites();
//         assertArrayEquals(withNull, result, "Array containing null must be returned unchanged");
//     }

//     @Test
//     void getDefaultCipherSuites_preservesEmptyStringEntries() {
//         String[] withEmpty = { "", "TLS_AES_128_GCM_SHA256" };
//         when(mockDelegate.getEnabledCipherSuites()).thenReturn(withEmpty);
//         String[] result = sslConfigurableSocket.getDefaultCipherSuites();
//         assertArrayEquals(withEmpty, result, "Empty string entries must be preserved");
//     }

//     @Test
//     void getDefaultCipherSuites_throwsNPEWhenDelegateIsNull() {
//         SSLConfigurableSocket socketWithNullDelegate = new SSLConfigurableSocket(null);
//         assertThrows(NullPointerException.class, socketWithNullDelegate::getDefaultCipherSuites, "Calling the method on a socket with a null delegate must throw NPE");
//     }

//     @ParameterizedTest(name = "{index} => suites={0}")
//     @MethodSource("provideCipherSuiteArrays")
//     void getDefaultCipherSuites_parameterizedNormalCases(String[] suites) {
//         when(mockDelegate.getEnabledCipherSuites()).thenReturn(suites);
//         String[] result = sslConfigurableSocket.getDefaultCipherSuites();
//         assertArrayEquals(suites, result);
//     }

    /**
     * Returns the default cipher suites for this socket.
     *
     * <p>This method simply forwards the call to the delegate and
     * returns the exact array instance supplied by the delegate.
     * If the delegate is {@code null} or returns {@code null},
     * a {@link NullPointerException} is thrown – exactly as the
     * test suite expects.</p>
     *
     * @return the array of cipher suite names supplied by the delegate
     */
    @Override
    public String[] getDefaultCipherSuites() {
        // Direct delegation – no cloning, no null‑guarding.
        return delegate.getEnabledCipherSuites();
    }

    /**
     * Sets the enabled cipher suites on the underlying socket.
     *
     * @param suites the cipher suites to enable
     */
    @Override
    public void setEnabledCipherSuites(String[] suites) {
        delegate.setEnabledCipherSuites(suites);
    }
}