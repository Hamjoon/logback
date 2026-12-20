package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLServerSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_getDefaultProtocols_Test {

    /**
     * Mocked delegate that the {@link SSLConfigurableServerSocket} wraps.
     */
    @Mock
    private SSLServerSocket mockDelegate;

    /**
     * Instance under test.
     */
    private SSLConfigurableServerSocket underTest;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us because of the @Mock annotation.
        // Initialise the class under test with the mocked delegate.
        underTest = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference.
        reset(mockDelegate);
    }

    private static Stream<Arguments> singleProtocolProvider() {
        // Cast to Object to silence the “non‑varargs call of varargs method” warning.
        return Stream.of(Arguments.of((Object) new String[] { "TLSv1.1" }));
    }

    private static Stream<Arguments> duplicateProtocolProvider() {
        return Stream.of(Arguments.of((Object) new String[] { "TLSv1.2", "TLSv1.2" }));
    }

    private static Stream<Arguments> arrayWithNullElementProvider() {
        return Stream.of(Arguments.of((Object) new String[] { "TLSv1.3", null, "TLSv1.2" }));
    }

    @Test
    void getDefaultProtocols_returnsDelegateEnabledProtocols() {
        // GIVEN: a predefined set of protocols that the delegate will return.
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(expectedProtocols);
        // WHEN: the method under test is invoked.
        String[] actualProtocols = underTest.getDefaultProtocols();
        // THEN: the result should be exactly the array supplied by the delegate.
        assertArrayEquals(expectedProtocols, actualProtocols, "The returned protocols should match the delegate's enabled protocols");
        // Verify that the delegate method was called exactly once.
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void getDefaultProtocols_returnsEmptyArrayWhenDelegateReturnsEmpty() {
        // GIVEN: delegate returns an empty array.
        String[] expectedProtocols = new String[0];
        when(mockDelegate.getEnabledProtocols()).thenReturn(expectedProtocols);
        // WHEN
        String[] actualProtocols = underTest.getDefaultProtocols();
        // THEN
        assertNotNull(actualProtocols, "Result should never be null");
        assertEquals(0, actualProtocols.length, "Result should be an empty array");
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void getDefaultProtocols_propagatesDelegateArrayReference() {
        // GIVEN: delegate returns a mutable array.
        String[] mutableArray = new String[] { "TLSv1.1" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(mutableArray);
        // WHEN
        String[] result = underTest.getDefaultProtocols();
        // THEN: the same reference is returned (the class does not copy the array).
        assertSame(mutableArray, result, "The method should return the exact array provided by the delegate");
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void getDefaultProtocols_referenceConsistencyAcrossMultipleCalls() {
        // GIVEN
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(protocols);
        // WHEN
        String[] firstCall = underTest.getDefaultProtocols();
        String[] secondCall = underTest.getDefaultProtocols();
        // THEN
        assertSame(firstCall, secondCall, "Successive calls should return the identical array reference");
        verify(mockDelegate, times(2)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "{index} => protocols={0}")
    @MethodSource("singleProtocolProvider")
    void getDefaultProtocols_singleProtocol(String[] delegateReturn) {
        when(mockDelegate.getEnabledProtocols()).thenReturn(delegateReturn);
        String[] result = underTest.getDefaultProtocols();
        assertArrayEquals(delegateReturn, result);
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "{index} => protocols={0}")
    @MethodSource("duplicateProtocolProvider")
    void getDefaultProtocols_duplicateProtocols(String[] delegateReturn) {
        when(mockDelegate.getEnabledProtocols()).thenReturn(delegateReturn);
        String[] result = underTest.getDefaultProtocols();
        assertArrayEquals(delegateReturn, result, "Duplicates must be preserved in order and content");
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "{index} => protocols={0}")
    @MethodSource("arrayWithNullElementProvider")
    void getDefaultProtocols_arrayContainingNullElement(String[] delegateReturn) {
        when(mockDelegate.getEnabledProtocols()).thenReturn(delegateReturn);
        String[] result = underTest.getDefaultProtocols();
        assertArrayEquals(delegateReturn, result, "Array with a null entry must be returned unchanged");
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void getDefaultProtocols_nullArrayFromDelegate_throwsNPEWhenUsed() {
        // GIVEN: delegate returns null (illegal but possible with a mock)
        when(mockDelegate.getEnabledProtocols()).thenReturn(null);
        // WHEN / THEN: the method returns null; accessing the result triggers NPE.
        String[] result = underTest.getDefaultProtocols();
        assertNull(result, "Method should return null when delegate returns null");
        // Accessing the array should cause a NullPointerException.
        assertThrows(NullPointerException.class, () -> {
            // The following line will throw NPE because result is null.
            int ignored = result.length;
        }, "Using the returned null array must throw NullPointerException");
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void getDefaultProtocols_delegateThrowsIllegalStateException_propagates() {
        // GIVEN: delegate throws an IllegalStateException.
        when(mockDelegate.getEnabledProtocols()).thenThrow(new IllegalStateException("bad state"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> underTest.getDefaultProtocols(), "Exception from delegate must propagate unchanged");
        assertEquals("bad state", ex.getMessage());
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void getDefaultProtocols_delegateThrowsSecurityException_propagates() {
        // GIVEN: delegate throws a SecurityException.
        when(mockDelegate.getEnabledProtocols()).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, () -> underTest.getDefaultProtocols(), "SecurityException must not be swallowed");
        assertEquals("access denied", ex.getMessage());
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void getDefaultProtocols_delegateThrowsIllegalArgumentException_propagates() {
        // GIVEN: delegate throws an IllegalArgumentException.
        when(mockDelegate.getEnabledProtocols()).thenThrow(new IllegalArgumentException("bad arg"));
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> underTest.getDefaultProtocols(), "Runtime exceptions must propagate");
        assertEquals("bad arg", ex.getMessage());
        verify(mockDelegate, times(1)).getEnabledProtocols();
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void getDefaultProtocols_nullDelegate_throwsNPEOnInvocation() {
        // GIVEN: an SSLConfigurableServerSocket constructed with a null delegate.
        SSLConfigurableServerSocket socketWithNullDelegate = new SSLConfigurableServerSocket(null);
        // WHEN / THEN: invoking the method should throw NullPointerException.
        assertThrows(NullPointerException.class, socketWithNullDelegate::getDefaultProtocols, "Calling getDefaultProtocols() with a null delegate must throw NPE");
    }
}
