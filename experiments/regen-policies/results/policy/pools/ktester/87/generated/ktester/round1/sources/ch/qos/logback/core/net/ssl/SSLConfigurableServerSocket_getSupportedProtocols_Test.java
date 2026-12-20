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
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_getSupportedProtocols_Test {

    // ---------------------------------------------------------------------
    @Mock
    private SSLServerSocket // mocked dependency
    mockDelegate;

    // object under test
    private SSLConfigurableServerSocket socket;

    // -----------------------------------------------------------------
    private static class ArgumentsHolder {

        final String[] protocols;

        final String description;

        ArgumentsHolder(String[] protocols, String description) {
            this.protocols = protocols;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // MockitoExtension already initialises @Mock fields, we only need to
        // create the wrapper instance with the mocked delegate.
        socket = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction bleed‑over between tests.
        reset(mockDelegate);
    }

    // -----------------------------------------------------------------
    private static Stream<ArgumentsHolder> provideProtocolArrays() {
        return Stream.of(new ArgumentsHolder(new String[] { "TLSv1.1" }, "Delegate reports exactly one supported protocol"), new ArgumentsHolder(new String[] { "TLSv1.2", null, "TLSv1.3" }, "Array contains a null entry among valid protocol names"), new ArgumentsHolder(new String[] { "SSLv2Hello", "TLSv1", "UNKNOWN_PROTO" }, "Array contains unusual, deprecated, or unknown protocol names"));
    }

    @Test
    void getSupportedProtocols_delegatesToUnderlyingSocket_andReturnsSameArray() {
        // GIVEN – a predefined list of protocols that the delegate will return
        String[] expected = { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(expected);
        // WHEN – the wrapper method is invoked
        String[] actual = socket.getSupportedProtocols();
        // THEN – the result should be exactly the array supplied by the delegate
        assertArrayEquals(expected, actual, "The wrapper must return the delegate's supported protocols");
        // AND – the delegate's method must have been called exactly once
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    @Test
    void getSupportedProtocols_returnsEmptyArrayWhenDelegateReturnsEmpty() {
        // GIVEN
        String[] expected = new String[0];
        when(mockDelegate.getSupportedProtocols()).thenReturn(expected);
        // WHEN
        String[] actual = socket.getSupportedProtocols();
        // THEN
        assertArrayEquals(expected, actual, "Empty array should be propagated unchanged");
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    @Test
    void getSupportedProtocols_returnsNullWhenDelegateReturnsNull() {
        // GIVEN
        when(mockDelegate.getSupportedProtocols()).thenReturn(null);
        // WHEN
        String[] actual = socket.getSupportedProtocols();
        // THEN
        assertNull(actual, "Null return from delegate should be propagated");
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    // -----------------------------------------------------------------
    @Test
    void getSupportedProtocols_propagatesRuntimeExceptionFromDelegate() {
        // GIVEN – delegate throws a RuntimeException
        RuntimeException ex = new RuntimeException("delegate failure");
        when(mockDelegate.getSupportedProtocols()).thenThrow(ex);
        // WHEN / THEN – the exception must bubble up unchanged
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> socket.getSupportedProtocols(), "The wrapper must not swallow RuntimeException from the delegate");
        assertSame(ex, thrown, "The same exception instance should be propagated");
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }

    // -----------------------------------------------------------------
    @Test
    void getSupportedProtocols_returnsSameArrayInstanceAsDelegate() {
        // GIVEN – a specific array instance
        String[] delegateArray = { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(delegateArray);
        // WHEN
        String[] returned = socket.getSupportedProtocols();
        // THEN – the returned reference must be identical (==) to the delegate's array
        assertSame(delegateArray, returned, "The wrapper should return the exact same array instance (no copy)");
    }

    // -----------------------------------------------------------------
    @Test
    void getSupportedProtocols_mutatingReturnedArrayAffectsDelegate() {
        // GIVEN – delegate returns a mutable array instance
        String[] mutableArray = { "TLSv1.2", "TLSv1.3" };
        when(mockDelegate.getSupportedProtocols()).thenReturn(mutableArray);
        // WHEN – obtain the array and mutate it
        String[] firstCall = socket.getSupportedProtocols();
        firstCall[0] = "MODIFIED";
        // THEN – a subsequent call reflects the mutation (same underlying array)
        String[] secondCall = socket.getSupportedProtocols();
        assertEquals("MODIFIED", secondCall[0], "Changes to the returned array must be visible on subsequent calls");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideProtocolArrays")
    void getSupportedProtocols_variousContentScenarios(ArgumentsHolder holder) {
        // GIVEN
        when(mockDelegate.getSupportedProtocols()).thenReturn(holder.protocols);
        // WHEN
        String[] actual = socket.getSupportedProtocols();
        // THEN
        assertArrayEquals(holder.protocols, actual, "The wrapper must return the exact array supplied by the delegate");
        verify(mockDelegate, times(1)).getSupportedProtocols();
    }
}
