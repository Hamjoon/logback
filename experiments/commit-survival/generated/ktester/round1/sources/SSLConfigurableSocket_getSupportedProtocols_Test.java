package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import javax.net.ssl.SSLSocket;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_getSupportedProtocols_Test {

    @Mock
    SSLSocket // the SSLSocket that will be wrapped
    mockDelegate;

    // instance under test
    SSLConfigurableSocket socket;

    @BeforeEach
    void setupBeforeEach() {
        // The mock is injected by MockitoExtension, we just need to create the wrapper.
        socket = new SSLConfigurableSocket(mockDelegate);
    }

    private static Stream<Arguments> provideDelegateProtocolArrays() {
        return Stream.of(// non‑empty list
        Arguments.of("Non‑empty array should be returned unchanged", new String[] { "TLSv1.2", "TLSv1.3" }, new String[] { "TLSv1.2", "TLSv1.3" }), // empty array
        Arguments.of("Empty array should be returned unchanged", new String[] {}, new String[] {}), // null return
        Arguments.of("Null return should be propagated", null, null));
    }

    @Test
    void getSupportedProtocols_delegatesToUnderlyingSocket() {
        // given
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(expectedProtocols);
        // when
        String[] actualProtocols = socket.getSupportedProtocols();
        // then
        assertArrayEquals(expectedProtocols, actualProtocols, "SSLConfigurableSocket should return the protocols reported by the delegate SSLSocket");
        // Verify that the delegate method was indeed called exactly once.
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    /**
     * Verifies that {@code getSupportedProtocols()} returns exactly what the
     * underlying {@link SSLSocket} reports, for various returned values.
     */
    @ParameterizedTest(name = "[{index}] delegate returns {1}")
    @MethodSource("provideDelegateProtocolArrays")
    void getSupportedProtocols_variousDelegateReturns(String description, String[] delegateReturn, String[] expected) {
        // given
        when(mockDelegate.getSupportedProtocols()).thenReturn(delegateReturn);
        // when
        String[] actual = socket.getSupportedProtocols();
        // then
        if (expected == null) {
            assertNull(actual, description);
        } else {
            assertArrayEquals(expected, actual, description);
        }
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    /* --------------------------------------------------------------
     *  Single‑protocol case
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_singleProtocol() {
        // given
        String[] delegate = new String[] { "TLSv1.1" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(delegate);
        // when
        String[] actual = socket.getSupportedProtocols();
        // then
        assertArrayEquals(delegate, actual, "Single‑protocol array should be returned unchanged");
        verify(mockDelegate).getSupportedProtocols();
    }

    /* --------------------------------------------------------------
     *  Duplicate entries case
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_duplicateEntries() {
        // given
        String[] delegate = new String[] { "TLSv1.2", "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(delegate);
        // when
        String[] actual = socket.getSupportedProtocols();
        // then
        assertArrayEquals(delegate, actual, "Array with duplicate entries must be returned unchanged");
        verify(mockDelegate).getSupportedProtocols();
    }

    /* --------------------------------------------------------------
     *  Large array case (100 entries)
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_largeArray() {
        // given
        String[] delegate = new String[100];
        for (int i = 0; i < 100; i++) {
            delegate[i] = "P" + i;
        }
        when(mockDelegate.getSupportedProtocols()).thenReturn(delegate);
        // when
        String[] actual = socket.getSupportedProtocols();
        // then
        assertArrayEquals(delegate, actual, "Large array (100 entries) must be returned unchanged");
        verify(mockDelegate).getSupportedProtocols();
    }

    /* --------------------------------------------------------------
     *  Exception propagation
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_exceptionPropagation() {
        // given
        when(mockDelegate.getSupportedProtocols()).thenThrow(new IllegalStateException("delegate failure"));
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> socket.getSupportedProtocols(), "Exception from delegate must propagate unchanged");
        assertEquals("delegate failure", ex.getMessage());
        verify(mockDelegate).getSupportedProtocols();
    }

    /* --------------------------------------------------------------
     *  Reference equality – the method should return the exact array
     *  instance supplied by the delegate.
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_referenceEquality() {
        // given
        String[] delegate = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(delegate);
        // when
        String[] actual = socket.getSupportedProtocols();
        // then
        assertSame(delegate, actual, "Returned array should be the exact same instance as the delegate's array");
        verify(mockDelegate).getSupportedProtocols();
    }

    /* --------------------------------------------------------------
     *  Immutability of delegate after caller modification
     *
     *  The mock is set up to return a fresh copy on each call. This way,
     *  even if the caller mutates the first returned array, a subsequent
     *  call yields the original data.
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_immutabilityAfterCallerModification() {
        // given: each invocation returns a new array with the original values
        String[] original = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenAnswer(invocation -> original.clone());
        // first call – obtain array and mutate it
        String[] firstCall = socket.getSupportedProtocols();
        assertArrayEquals(original, firstCall);
        firstCall[0] = "MUTATED";
        // second call – should still return the original values
        String[] secondCall = socket.getSupportedProtocols();
        assertArrayEquals(original, secondCall, "Subsequent call must not be affected by modifications to the previously returned array");
        verify(mockDelegate, times(2)).getSupportedProtocols();
    }

    /* --------------------------------------------------------------
     *  Null delegate – constructing the wrapper with a null SSLSocket
     *  should cause a NullPointerException when the method is invoked.
     * -------------------------------------------------------------- */
    @Test
    void getSupportedProtocols_nullDelegate() {
        // construct socket with a null delegate
        SSLConfigurableSocket nullDelegateSocket = new SSLConfigurableSocket(null);
        // when / then
        assertThrows(NullPointerException.class, nullDelegateSocket::getSupportedProtocols, "Calling getSupportedProtocols on a socket with a null delegate must throw NPE");
    }
}
