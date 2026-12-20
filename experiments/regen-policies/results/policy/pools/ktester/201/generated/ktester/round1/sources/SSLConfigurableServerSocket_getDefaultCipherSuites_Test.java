package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLServerSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_getDefaultCipherSuites_Test {

    /**
     * Mocked delegate that the {@link SSLConfigurableServerSocket} wraps.
     */
    @Mock
    SSLServerSocket delegate;

    /**
     * Instance under test.
     */
    SSLConfigurableServerSocket underTest;

    @BeforeEach
    void setupBeforeEach() {
        // The MockitoExtension injects the @Mock fields, we can now create the wrapper.
        underTest = new SSLConfigurableServerSocket(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep each test isolated.
        reset(delegate);
    }

    private static Stream<Arguments> normalAndEmptyProvider() {
        return Stream.of(// Typical non‑empty list
        Arguments.of(new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_256_CBC_SHA" }, "Typical cipher suites"), // Empty list
        Arguments.of(new String[] {}, "Empty cipher suite list"));
    }

    @Test
    void getDefaultCipherSuites_returnsDelegateEnabledCipherSuites() {
        // GIVEN: a predefined list of cipher suites that the delegate will return.
        String[] expectedCipherSuites = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256", "TLS_ECDHE_ECDSA_WITH_AES_256_GCM_SHA384" };
        when(delegate.getEnabledCipherSuites()).thenReturn(expectedCipherSuites);
        // WHEN: the method under test is invoked.
        String[] actualCipherSuites = underTest.getDefaultCipherSuites();
        // THEN: the result should be exactly the array supplied by the delegate.
        assertArrayEquals(expectedCipherSuites, actualCipherSuites, "The returned cipher suites should match those provided by the delegate");
        // Verify that the delegate method was called exactly once.
        verify(delegate, times(1)).getEnabledCipherSuites();
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("normalAndEmptyProvider")
    void getDefaultCipherSuites_returnsDelegateArray(String[] delegateResult, String description) {
        // GIVEN: the delegate is stubbed to return the supplied array.
        when(delegate.getEnabledCipherSuites()).thenReturn(delegateResult);
        // WHEN: the method under test is invoked.
        String[] actual = underTest.getDefaultCipherSuites();
        // THEN: the returned array must be exactly the same content (and reference) as the delegate's.
        assertArrayEquals(delegateResult, actual, "Returned array must match the delegate's array for case: " + description);
        // Also verify that the delegate method was called exactly once.
        verify(delegate, times(1)).getEnabledCipherSuites();
    }

    @Test
    void getDefaultCipherSuites_propagatesNullFromDelegate() {
        // GIVEN: delegate returns null (even though JDK spec says it shouldn't).
        when(delegate.getEnabledCipherSuites()).thenReturn(null);
        // WHEN: invoke the method.
        String[] actual = underTest.getDefaultCipherSuites();
        // THEN: the result should be null – we simply propagate whatever we receive.
        assertNull(actual, "Method should return null when delegate returns null");
        verify(delegate, times(1)).getEnabledCipherSuites();
    }

    @Test
    void getDefaultCipherSuites_returnsExactArrayReference() {
        // GIVEN: a mutable array that the delegate will always return.
        String[] mutableArray = new String[] { "TLS_FAKE_1", "TLS_FAKE_2" };
        when(delegate.getEnabledCipherSuites()).thenReturn(mutableArray);
        // WHEN: first call – capture the reference.
        String[] firstCall = underTest.getDefaultCipherSuites();
        // THEN: the reference must be the same object.
        assertSame(mutableArray, firstCall, "Method must return the exact array instance supplied by the delegate");
        // Modify the returned array.
        firstCall[0] = "TLS_MODIFIED";
        // WHEN: second call – delegate still returns the same mutable array.
        String[] secondCall = underTest.getDefaultCipherSuites();
        // THEN: the modification should be visible, proving no copy was made.
        assertEquals("TLS_MODIFIED", secondCall[0], "Changes to the returned array must be reflected on subsequent calls");
    }

    @Test
    void getDefaultCipherSuites_nullDelegate_throwsNullPointerException() {
        // GIVEN: an instance created with a null delegate.
        SSLConfigurableServerSocket socketWithNullDelegate = new SSLConfigurableServerSocket(null);
        // WHEN / THEN: invoking the method must throw NPE because we dereference the delegate.
        assertThrows(NullPointerException.class, socketWithNullDelegate::getDefaultCipherSuites, "Calling getDefaultCipherSuites on a socket with null delegate should throw NPE");
    }

    @Test
    void getDefaultCipherSuites_delegateThrowsSecurityException_propagates() {
        // GIVEN: delegate throws a SecurityException.
        when(delegate.getEnabledCipherSuites()).thenThrow(new SecurityException("restricted"));
        // WHEN / THEN: the same exception must bubble up.
        SecurityException thrown = assertThrows(SecurityException.class, underTest::getDefaultCipherSuites, "SecurityException from delegate must be propagated");
        assertEquals("restricted", thrown.getMessage());
    }

    @Test
    void getDefaultCipherSuites_delegateThrowsRuntimeException_propagates() {
        // GIVEN: delegate throws an unexpected RuntimeException (IllegalArgumentException here).
        when(delegate.getEnabledCipherSuites()).thenThrow(new IllegalArgumentException("bad arg"));
        // WHEN / THEN: the exception must not be caught.
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, underTest::getDefaultCipherSuites, "RuntimeException from delegate must be propagated");
        assertEquals("bad arg", thrown.getMessage());
    }
}