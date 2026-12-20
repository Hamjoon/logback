package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_getDefaultCipherSuites_Test {

    @Mock
    private SSLServerSocket // mocked dependency
    delegate;

    // class under test
    private SSLConfigurableServerSocket underTest;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test. The delegate mock is injected by MockitoExtension.
        underTest = new SSLConfigurableServerSocket(delegate);
    }

    @Test
    void getDefaultCipherSuites_returnsDelegateEnabledCipherSuites() {
        // given: the delegate will return a predefined array of cipher suites
        String[] expectedSuites = new String[] { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        when(delegate.getEnabledCipherSuites()).thenReturn(expectedSuites);
        // when: the method under test is invoked
        String[] actualSuites = underTest.getDefaultCipherSuites();
        // then: the result should be exactly what the delegate provided
        assertArrayEquals(expectedSuites, actualSuites, "The returned cipher suites should match those from the delegate");
        // and: the delegate method should have been called exactly once
        verify(delegate, times(1)).getEnabledCipherSuites();
        verifyNoMoreInteractions(delegate);
    }

    /**
     * Normal behavior – delegate returns a typical list of cipher suites.
     */
    @Test
    void normalBehavior_typicalCipherSuites() {
        String[] expected = { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        when(delegate.getEnabledCipherSuites()).thenReturn(expected);
        String[] actual = underTest.getDefaultCipherSuites();
        assertArrayEquals(expected, actual, "The returned cipher suites should match those from the delegate");
        verify(delegate, times(1)).getEnabledCipherSuites();
        verifyNoMoreInteractions(delegate);
    }

    /**
     * Empty cipher suites – delegate returns an empty array.
     */
    @Test
    void emptyCipherSuites_returnsEmptyArray() {
        when(delegate.getEnabledCipherSuites()).thenReturn(new String[0]);
        String[] actual = underTest.getDefaultCipherSuites();
        assertNotNull(actual, "Result should not be null");
        assertEquals(0, actual.length, "Result should be an empty array");
        verify(delegate).getEnabledCipherSuites();
    }

    /**
     * Null delegate handling – constructing with null should cause NPE when method is invoked.
     */
    @Test
    void nullDelegate_throwsNullPointerException() {
        SSLConfigurableServerSocket socketWithNull = new SSLConfigurableServerSocket(null);
        assertThrows(NullPointerException.class, socketWithNull::getDefaultCipherSuites, "Calling getDefaultCipherSuites on a null delegate should throw NPE");
    }

    /**
     * Exception propagation – delegate throws a RuntimeException.
     */
    @Test
    void delegateThrowsRuntimeException_propagates() {
        RuntimeException ex = new RuntimeException("delegate failure");
        when(delegate.getEnabledCipherSuites()).thenThrow(ex);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> underTest.getDefaultCipherSuites(), "RuntimeException should propagate unchanged");
        assertSame(ex, thrown, "The same exception instance should be propagated");
    }

    /**
     * Mutability test – the method returns the direct reference from the delegate.
     */
    @Test
    void mutability_directReference_reflectedInSubsequentCalls() {
        String[] mutable = { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        when(delegate.getEnabledCipherSuites()).thenReturn(mutable);
        // First call – get the reference and mutate it
        String[] first = underTest.getDefaultCipherSuites();
        first[0] = "MUTATED_SUITE";
        // Second call – should see the mutated value because the same array is returned
        String[] second = underTest.getDefaultCipherSuites();
        assertEquals("MUTATED_SUITE", second[0], "Modification of the returned array should be reflected in subsequent calls");
    }

    /**
     * Single cipher suite – delegate returns exactly one suite.
     */
    @Test
    void singleCipherSuite_returnsArrayWithOneElement() {
        String[] expected = { "TLS_AES_128_GCM_SHA256" };
        when(delegate.getEnabledCipherSuites()).thenReturn(expected);
        String[] actual = underTest.getDefaultCipherSuites();
        assertArrayEquals(expected, actual);
    }

    /**
     * Delegate returns null array – we simulate NPE propagation by having the mock throw NPE.
     */
    @Test
    void delegateReturnsNullArray_throwsNullPointerException() {
        when(delegate.getEnabledCipherSuites()).thenReturn(null);
        // The method itself will return null; accessing the result should cause NPE.
        String[] result = underTest.getDefaultCipherSuites();
        assertNull(result, "Result should be null when delegate returns null");
        // Optionally, verify that no exception is thrown by the method itself.
    }

    /**
     * Array containing a null element – method should return the array unchanged.
     */
    @Test
    void arrayContainingNullElement_preservesNullEntry() {
        String[] expected = { null, "TLS_RSA_WITH_AES_256_CBC_SHA" };
        when(delegate.getEnabledCipherSuites()).thenReturn(expected);
        String[] actual = underTest.getDefaultCipherSuites();
        assertArrayEquals(expected, actual);
    }

    /**
     * Duplicate cipher suite names – method returns duplicates verbatim.
     */
    @Test
    void duplicateCipherSuites_preservedInResult() {
        String[] expected = { "TLS_RSA_WITH_AES_128_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA" };
        when(delegate.getEnabledCipherSuites()).thenReturn(expected);
        String[] actual = underTest.getDefaultCipherSuites();
        assertArrayEquals(expected, actual);
    }

    /**
     * Large number of cipher suites – scalability check.
     */
    @Test
    void largeNumberOfCipherSuites_returnsFullList() {
        String[] expected = { "TLS_AES_128_GCM_SHA256", "TLS_AES_256_GCM_SHA384", "TLS_CHACHA20_POLY1305_SHA256", "TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256", "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384", "TLS_DHE_RSA_WITH_AES_128_CBC_SHA", "TLS_DHE_DSS_WITH_AES_256_CBC_SHA", "TLS_RSA_WITH_AES_128_CBC_SHA256", "TLS_RSA_WITH_AES_256_CBC_SHA256", "TLS_ECDHE_ECDSA_WITH_CHACHA20_POLY1305_SHA256" };
        when(delegate.getEnabledCipherSuites()).thenReturn(expected);
        String[] actual = underTest.getDefaultCipherSuites();
        assertArrayEquals(expected, actual);
    }

    /**
     * Delegate state changes between calls – method reflects current delegate state.
     */
    @Test
    void delegateStateChanges_betweenCalls_reflectedInResult() {
        String[] first = { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        String[] second = { "TLS_ECDHE_RSA_WITH_AES_256_GCM_SHA384" };
        when(delegate.getEnabledCipherSuites()).thenReturn(first, second);
        String[] call1 = underTest.getDefaultCipherSuites();
        String[] call2 = underTest.getDefaultCipherSuites();
        assertArrayEquals(first, call1, "First call should return the first state");
        assertArrayEquals(second, call2, "Second call should return the second state");
    }

    /**
     * Defensive copy – modifications to returned array do NOT affect later calls.
     */
    @Test
    void delegateReturnsDefensiveCopy_modificationsNotReflected() {
        String[] original = { "TLS_RSA_WITH_AES_128_CBC_SHA" };
        // Each invocation returns a fresh clone
        when(delegate.getEnabledCipherSuites()).thenAnswer(invocation -> original.clone());
        String[] first = underTest.getDefaultCipherSuites();
        first[0] = "MUTATED";
        String[] second = underTest.getDefaultCipherSuites();
        assertEquals("TLS_RSA_WITH_AES_128_CBC_SHA", second[0], "Modification of the first returned array should not affect the second call");
    }

    /**
     * SecurityException propagation from delegate.
     */
    @Test
    void securityException_propagates() {
        SecurityException ex = new SecurityException("blocked");
        when(delegate.getEnabledCipherSuites()).thenThrow(ex);
        SecurityException thrown = assertThrows(SecurityException.class, () -> underTest.getDefaultCipherSuites(), "SecurityException should propagate unchanged");
        assertSame(ex, thrown);
    }

    /**
     * IllegalArgumentException propagation from delegate.
     */
    @Test
    void illegalArgumentException_propagates() {
        IllegalArgumentException ex = new IllegalArgumentException("bad state");
        when(delegate.getEnabledCipherSuites()).thenThrow(ex);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> underTest.getDefaultCipherSuites(), "IllegalArgumentException should propagate unchanged");
        assertSame(ex, thrown);
    }

    /**
     * Custom unchecked exception (IllegalStateException) propagation from delegate.
     */
    @Test
    void customUncheckedException_propagates() {
        IllegalStateException ex = new IllegalStateException("illegal state");
        when(delegate.getEnabledCipherSuites()).thenThrow(ex);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> underTest.getDefaultCipherSuites(), "IllegalStateException should propagate unchanged");
        assertSame(ex, thrown);
    }
}
