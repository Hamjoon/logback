package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import javax.net.ssl.SSLSocket;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableSocket_setEnabledProtocols_Test {

    /**
     * Mocked delegate socket that the wrapper will forward calls to.
     */
    @Mock
    private SSLSocket mockDelegate;

    /**
     * Instance under test.
     */
    private SSLConfigurableSocket socketWrapper;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates the mock for us (annotated with @Mock).
        // Initialise the wrapper with the mocked delegate.
        socketWrapper = new SSLConfigurableSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interference between tests.
        reset(mockDelegate);
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for cases where the wrapper should simply
     *  forward the array unchanged and no exception is expected.
     * -------------------------------------------------------------- */
    private static Stream<Arguments> validProtocolArrays() {
        return Stream.of(// Single protocol
        Arguments.of(new String[] { "TLSv1.2" }, "Pass a single supported protocol; the method should forward the array unchanged to the underlying SSLSocket."), // Multiple protocols
        Arguments.of(new String[] { "TLSv1.2", "TLSv1.3" }, "Pass multiple supported protocols; the method must forward the exact array to the delegate."), // Empty array
        Arguments.of(new String[0], "An empty array is a valid input; the method should forward it unchanged and not raise any error."), // Duplicate entries
        Arguments.of(new String[] { "TLSv1.2", "TLSv1.2" }, "Duplicate entries are allowed by SSLSocket; the method should forward the array unchanged and succeed."), // Whitespace‑containing strings (expected to cause IllegalArgumentException – handled in a separate test)
        // Empty string element (expected to cause IllegalArgumentException – handled in a separate test)
        // The above two are deliberately omitted from this stream because they are exception cases.
        // Null element inside array (exception case – separate test)
        // Unsupported protocol (exception case – separate test)
        // Null array (exception case – separate test)
        // RuntimeException from delegate (exception case – separate test)
        // Array mutability (special verification – separate test)
        // Single protocol again for clarity
        Arguments.of(new String[] { "TLSv1.2" }, "Baseline valid case – single protocol."));
    }

    @Test
    void setEnabledProtocols_delegatesToUnderlyingSocket() {
        // GIVEN
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        // WHEN
        socketWrapper.setEnabledProtocols(protocols);
        // THEN
        // Verify that the delegate's setEnabledProtocols method was called exactly once
        // with the same array instance (or an equal array). Mockito matches by reference,
        // so we use eq to compare contents.
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    @Test
    void setEnabledProtocols_withEmptyArray_delegatesCorrectly() {
        // GIVEN
        String[] empty = new String[0];
        // WHEN
        socketWrapper.setEnabledProtocols(empty);
        // THEN
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(empty));
    }

    @Test
    void setEnabledProtocols_withNull_throwsNullPointerException() {
        // GIVEN
        String[] nullArray = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> socketWrapper.setEnabledProtocols(nullArray));
        // No interaction with the delegate should have occurred.
        verifyNoInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("validProtocolArrays")
    void setEnabledProtocols_delegatesValidArrays(String[] protocols, String description) {
        // WHEN
        socketWrapper.setEnabledProtocols(protocols);
        // THEN
        // Verify that the delegate receives exactly the same array reference.
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
        verifyNoMoreInteractions(mockDelegate);
    }

    /* --------------------------------------------------------------
     *  Tests for null array – delegate should receive null and the
     *  underlying socket throws IllegalArgumentException which must
     *  propagate.
     * -------------------------------------------------------------- */
    @Test
    void setEnabledProtocols_nullArray_delegatesAndPropagatesIllegalArgumentException() {
        // GIVEN
        doThrow(new IllegalArgumentException("null not allowed")).when(mockDelegate).setEnabledProtocols(isNull());
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> socketWrapper.setEnabledProtocols(null));
        assertEquals("null not allowed", thrown.getMessage());
        verify(mockDelegate, times(1)).setEnabledProtocols(isNull());
        verifyNoMoreInteractions(mockDelegate);
    }

    /* --------------------------------------------------------------
     *  Tests where the delegate is expected to throw IllegalArgumentException
     *  because the supplied array contains invalid data.
     * -------------------------------------------------------------- */
    @Test
    void setEnabledProtocols_arrayContainingNullElement_propagatesIllegalArgumentException() {
        String[] protocols = new String[] { "TLSv1.2", null, "TLSv1.3" };
        doThrow(new IllegalArgumentException("null element")).when(mockDelegate).setEnabledProtocols(argThat(arr -> arr != null && arr[1] == null));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> socketWrapper.setEnabledProtocols(protocols));
        assertEquals("null element", thrown.getMessage());
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    @Test
    void setEnabledProtocols_unsupportedProtocol_propagatesIllegalArgumentException() {
        String[] protocols = new String[] { "TLSv1.2", "UNSUPPORTED_PROTO" };
        doThrow(new IllegalArgumentException("unsupported protocol")).when(mockDelegate).setEnabledProtocols(argThat(arr -> arr != null && arr.length == 2 && "UNSUPPORTED_PROTO".equals(arr[1])));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> socketWrapper.setEnabledProtocols(protocols));
        assertEquals("unsupported protocol", thrown.getMessage());
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    @Test
    void setEnabledProtocols_whitespaceProtocolNames_propagatesIllegalArgumentException() {
        String[] protocols = new String[] { " TLSv1.2 ", "TLSv1.3" };
        doThrow(new IllegalArgumentException("whitespace not allowed")).when(mockDelegate).setEnabledProtocols(argThat(arr -> arr != null && " TLSv1.2 ".equals(arr[0])));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> socketWrapper.setEnabledProtocols(protocols));
        assertEquals("whitespace not allowed", thrown.getMessage());
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    @Test
    void setEnabledProtocols_emptyStringElement_propagatesIllegalArgumentException() {
        String[] protocols = new String[] { "TLSv1.2", "" };
        doThrow(new IllegalArgumentException("empty string not allowed")).when(mockDelegate).setEnabledProtocols(argThat(arr -> arr != null && "".equals(arr[1])));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> socketWrapper.setEnabledProtocols(protocols));
        assertEquals("empty string not allowed", thrown.getMessage());
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    /* --------------------------------------------------------------
     *  Test that a RuntimeException from the delegate propagates unchanged.
     * -------------------------------------------------------------- */
    @Test
    void setEnabledProtocols_delegateThrowsRuntimeException_propagates() {
        String[] protocols = new String[] { "TLSv1.2" };
        doThrow(new IllegalStateException("delegate failure")).when(mockDelegate).setEnabledProtocols(eq(protocols));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> socketWrapper.setEnabledProtocols(protocols));
        assertEquals("delegate failure", thrown.getMessage());
        verify(mockDelegate, times(1)).setEnabledProtocols(eq(protocols));
    }

    /* --------------------------------------------------------------
     *  Verify that the wrapper does NOT clone the array – the delegate
     *  receives the original mutable reference.
     * -------------------------------------------------------------- */
    @Test
    void setEnabledProtocols_arrayMutability_originalReferenceIsUsed() {
        String[] protocols = new String[] { "TLSv1.2" };
        // Capture the argument passed to the delegate.
        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        // WHEN
        socketWrapper.setEnabledProtocols(protocols);
        // THEN – capture and assert same reference.
        verify(mockDelegate).setEnabledProtocols(captor.capture());
        String[] captured = captor.getValue();
        assertSame(protocols, captured, "Delegate should receive the same array reference");
        // Mutate the original array after the call.
        protocols[0] = "TLSv1.3";
        // The captured reference should reflect the mutation.
        assertEquals("TLSv1.3", captured[0], "Changes to the original array after the call must be visible to the delegate");
    }
}