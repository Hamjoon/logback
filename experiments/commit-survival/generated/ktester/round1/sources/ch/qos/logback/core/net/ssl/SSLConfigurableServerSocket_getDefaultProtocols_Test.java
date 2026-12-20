package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocket;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_getDefaultProtocols_Test {

    @Mock
    private SSLServerSocket mockDelegate;

    private SSLConfigurableServerSocket socketUnderTest;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito @Mock fields are initialized by the extension,
        // we just need to create the object under test.
        socketUnderTest = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions occurred.
        verifyNoMoreInteractions(mockDelegate);
    }

    /* --------------------------------------------------------------
     *  Parameterized test covering several simple return‑value cases
     * -------------------------------------------------------------- */
    private static Stream<Arguments> provideProtocolArrays() {
        return Stream.of(Arguments.of(new String[] { "TLSv1.2", "TLSv1.3" }, "two protocols"), Arguments.of(new String[0], "empty array"), Arguments.of(null, "null return"));
    }

    @Test
    void getDefaultProtocols_returnsDelegateEnabledProtocols() {
        // GIVEN
        String[] expectedProtocols = new String[] { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(expectedProtocols);
        // WHEN
        String[] actualProtocols = socketUnderTest.getDefaultProtocols();
        // THEN
        assertArrayEquals(expectedProtocols, actualProtocols, "The returned protocols should match the delegate's enabled protocols");
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_returnsEmptyArrayWhenDelegateHasNone() {
        // GIVEN
        String[] expectedProtocols = new String[0];
        when(mockDelegate.getEnabledProtocols()).thenReturn(expectedProtocols);
        // WHEN
        String[] actualProtocols = socketUnderTest.getDefaultProtocols();
        // THEN
        assertArrayEquals(expectedProtocols, actualProtocols, "An empty array should be returned when the delegate reports no enabled protocols");
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_propagatesNullReturn() {
        // GIVEN
        when(mockDelegate.getEnabledProtocols()).thenReturn(null);
        // WHEN
        String[] result = socketUnderTest.getDefaultProtocols();
        // THEN
        assertNull(result, "When the delegate returns null the wrapper should also return null");
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_propagatesArrayContainingNullElement() {
        // GIVEN
        String[] arrayWithNull = new String[] { null };
        when(mockDelegate.getEnabledProtocols()).thenReturn(arrayWithNull);
        // WHEN
        String[] result = socketUnderTest.getDefaultProtocols();
        // THEN
        assertArrayEquals(arrayWithNull, result, "The wrapper must return the array unchanged, even if it contains a null element");
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_returnsDuplicateEntriesUnchanged() {
        // GIVEN
        String[] duplicates = new String[] { "TLSv1.2", "TLSv1.2" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(duplicates);
        // WHEN
        String[] result = socketUnderTest.getDefaultProtocols();
        // THEN
        assertArrayEquals(duplicates, result, "Duplicate protocol names must be preserved exactly as supplied by the delegate");
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_preservesMixedCaseStrings() {
        // GIVEN
        String[] mixedCase = new String[] { "tlsv1.2", "TLSv1.3" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(mixedCase);
        // WHEN
        String[] result = socketUnderTest.getDefaultProtocols();
        // THEN
        assertArrayEquals(mixedCase, result, "The method must not alter the case of protocol strings");
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_returnsSameArrayInstance() {
        // GIVEN
        String[] instanceX = new String[] { "TLSv1.2" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(instanceX);
        // WHEN
        String[] result = socketUnderTest.getDefaultProtocols();
        // THEN
        assertSame(instanceX, result, "The wrapper should return the exact array instance provided by the delegate (no defensive copy)");
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_realSslServerSocket_returnsNonEmptyArray() throws IOException {
        // This test uses a real SSLServerSocket created via the default factory.
        // It verifies that the wrapper works in a production‑like environment.
        SSLServerSocket realSocket = null;
        try {
            SSLServerSocketFactory factory = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
            // bind to an arbitrary free port
            realSocket = (SSLServerSocket) factory.createServerSocket(0);
            SSLConfigurableServerSocket realWrapper = new SSLConfigurableServerSocket(realSocket);
            String[] enabled = realWrapper.getDefaultProtocols();
            assertNotNull(enabled, "Enabled protocols must not be null for a real socket");
            assertTrue(enabled.length > 0, "Enabled protocols should contain at least one entry (e.g., TLSv1.2 or TLSv1.3)");
        } finally {
            if (realSocket != null && !realSocket.isClosed()) {
                realSocket.close();
            }
        }
    }

    @Test
    void getDefaultProtocols_nullDelegate_throwsNullPointerException() {
        // Construct the wrapper with a null delegate – the constructor itself does not throw,
        // but invoking the method should result in NPE because the delegate is dereferenced.
        SSLConfigurableServerSocket socket = new SSLConfigurableServerSocket(null);
        assertThrows(NullPointerException.class, socket::getDefaultProtocols, "Calling getDefaultProtocols() on a wrapper with a null delegate must throw NPE");
    }

    @Test
    void getDefaultProtocols_arrayMutability_isExposed() {
        // GIVEN
        String[] mutableArray = new String[] { "TLSv1.2" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(mutableArray);
        // WHEN – first call returns the mutable array
        String[] firstCall = socketUnderTest.getDefaultProtocols();
        // mutate the returned array
        firstCall[0] = "MUTATED";
        // THEN – a second call should see the mutated value (same reference)
        String[] secondCall = socketUnderTest.getDefaultProtocols();
        assertSame(firstCall, secondCall, "Subsequent calls must return the same mutable array instance");
        assertEquals("MUTATED", secondCall[0], "Modification of the returned array must be reflected on later calls");
        verify(mockDelegate, times(2)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_delegateThrowsIllegalStateException_isPropagated() {
        // GIVEN
        when(mockDelegate.getEnabledProtocols()).thenThrow(new IllegalStateException("socket closed"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, socketUnderTest::getDefaultProtocols, "IllegalStateException from the delegate must be propagated unchanged");
        assertEquals("socket closed", ex.getMessage());
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_delegateThrowsNullPointerException_isPropagated() {
        // GIVEN
        when(mockDelegate.getEnabledProtocols()).thenThrow(new NullPointerException("internal state null"));
        // WHEN / THEN
        NullPointerException ex = assertThrows(NullPointerException.class, socketUnderTest::getDefaultProtocols, "NullPointerException from the delegate must be propagated unchanged");
        assertEquals("internal state null", ex.getMessage());
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_delegateThrowsUnsupportedOperationException_isPropagated() {
        // GIVEN
        when(mockDelegate.getEnabledProtocols()).thenThrow(new UnsupportedOperationException("operation not supported"));
        // WHEN / THEN
        UnsupportedOperationException ex = assertThrows(UnsupportedOperationException.class, socketUnderTest::getDefaultProtocols, "UnsupportedOperationException from the delegate must be propagated unchanged");
        assertEquals("operation not supported", ex.getMessage());
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_delegateThrowsSecurityException_isPropagated() {
        // GIVEN
        when(mockDelegate.getEnabledProtocols()).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN
        SecurityException ex = assertThrows(SecurityException.class, socketUnderTest::getDefaultProtocols, "SecurityException from the delegate must be propagated unchanged");
        assertEquals("access denied", ex.getMessage());
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @Test
    void getDefaultProtocols_callsDelegateExactlyOnce() {
        // GIVEN
        String[] protocols = new String[] { "TLSv1.2" };
        when(mockDelegate.getEnabledProtocols()).thenReturn(protocols);
        // WHEN
        socketUnderTest.getDefaultProtocols();
        // THEN – verification is already performed in @AfterEach, but we also assert here explicitly
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }

    @ParameterizedTest(name = "getDefaultProtocols returns {1}")
    @MethodSource("provideProtocolArrays")
    void getDefaultProtocols_variousReturnValues(String[] delegateReturn, String description) {
        when(mockDelegate.getEnabledProtocols()).thenReturn(delegateReturn);
        if (delegateReturn == null) {
            assertNull(socketUnderTest.getDefaultProtocols(), "Expected null when delegate returns null");
        } else {
            assertArrayEquals(delegateReturn, socketUnderTest.getDefaultProtocols(), "Returned array should match delegate's array");
        }
        verify(mockDelegate, times(1)).getEnabledProtocols();
    }
}