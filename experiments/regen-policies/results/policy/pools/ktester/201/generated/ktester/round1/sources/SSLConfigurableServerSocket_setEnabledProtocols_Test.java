package ch.qos.logback.core.net.ssl;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import javax.net.ssl.SSLServerSocket;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.isNull;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SSLConfigurableServerSocket_setEnabledProtocols_Test {

    @Mock
    private SSLServerSocket // mocked dependency
    mockDelegate;

    // class under test
    private SSLConfigurableServerSocket socket;

    @BeforeEach
    void setupBeforeEach() {
        // Create the wrapper with the mocked delegate before each test.
        socket = new SSLConfigurableServerSocket(mockDelegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep tests isolated.
        reset(mockDelegate);
    }

    /**
     * Group: testSetEnabledProtocols_NullArray
     */
    static Stream<Arguments> nullArrayProvider() {
        // A single null element – the outer Arguments array is non‑null.
        return Stream.of(Arguments.of((Object) null));
    }

    /**
     * Group: testSetEnabledProtocols_UnsupportedProtocol
     */
    static Stream<Arguments> unsupportedProtocolProvider() {
        return Stream.of(Arguments.of((Object) new String[] { "UNSUPPORTED_PROTO" }));
    }

    /**
     * Group: testSetEnabledProtocols_NullElement
     */
    static Stream<Arguments> nullElementProvider() {
        return Stream.of(Arguments.of((Object) new String[] { null }));
    }

    /**
     * Group: testSetEnabledProtocols_EmptyArray
     */
    static Stream<Arguments> emptyArrayProvider() {
        return Stream.of(Arguments.of((Object) new String[0]));
    }

    /**
     * Group: testSetEnabledProtocols_ValidProtocol
     */
    static Stream<Arguments> validProtocolProvider() {
        return Stream.of(Arguments.of((Object) new String[] { "TLSv1.2" }), Arguments.of((Object) new String[] { "TLSv1.2", "TLSv1.3" }));
    }

    @Test
    void setEnabledProtocols_delegatesCallToUnderlyingSocket() {
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        socket.setEnabledProtocols(protocols);
        verify(mockDelegate, times(1)).setEnabledProtocols(protocols);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledProtocols_withEmptyArray_delegatesCorrectly() {
        String[] empty = new String[0];
        socket.setEnabledProtocols(empty);
        verify(mockDelegate).setEnabledProtocols(empty);
        verifyNoMoreInteractions(mockDelegate);
    }

    @Test
    void setEnabledProtocols_withNullArray_delegatesNull() {
        String[] nullArray = null;
        socket.setEnabledProtocols(nullArray);
        verify(mockDelegate).setEnabledProtocols(nullArray);
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "null array → throws NullPointerException")
    @MethodSource("nullArrayProvider")
    void testSetEnabledProtocols_NullArray(String[] protocols) {
        // The delegate is expected to throw NPE when receiving a null argument.
        doThrow(new NullPointerException("delegate NPE")).when(mockDelegate).setEnabledProtocols(isNull());
        // Verify that the wrapper propagates the exception.
        assertThrows(NullPointerException.class, () -> socket.setEnabledProtocols(protocols));
        // Ensure the delegate was actually invoked with a null argument.
        verify(mockDelegate).setEnabledProtocols(isNull());
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "unsupported protocol → throws IllegalArgumentException")
    @MethodSource("unsupportedProtocolProvider")
    void testSetEnabledProtocols_UnsupportedProtocol(String[] protocols) {
        // Simulate the delegate rejecting an unsupported protocol.
        doThrow(new IllegalArgumentException("unsupported protocol")).when(mockDelegate).setEnabledProtocols(eq(protocols));
        assertThrows(IllegalArgumentException.class, () -> socket.setEnabledProtocols(protocols));
        verify(mockDelegate).setEnabledProtocols(eq(protocols));
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "array containing null element → throws IllegalArgumentException")
    @MethodSource("nullElementProvider")
    void testSetEnabledProtocols_NullElement(String[] protocols) {
        // Simulate the delegate throwing IllegalArgumentException for a null element.
        doThrow(new IllegalArgumentException("null element")).when(mockDelegate).setEnabledProtocols(eq(protocols));
        assertThrows(IllegalArgumentException.class, () -> socket.setEnabledProtocols(protocols));
        verify(mockDelegate).setEnabledProtocols(eq(protocols));
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "empty array → throws IllegalArgumentException")
    @MethodSource("emptyArrayProvider")
    void testSetEnabledProtocols_EmptyArray(String[] protocols) {
        // Simulate the delegate rejecting an empty protocol list.
        doThrow(new IllegalArgumentException("empty array")).when(mockDelegate).setEnabledProtocols(eq(protocols));
        assertThrows(IllegalArgumentException.class, () -> socket.setEnabledProtocols(protocols));
        verify(mockDelegate).setEnabledProtocols(eq(protocols));
        verifyNoMoreInteractions(mockDelegate);
    }

    @ParameterizedTest(name = "valid protocols {0} → no exception")
    @MethodSource("validProtocolProvider")
    void testSetEnabledProtocols_ValidProtocol(String[] protocols) {
        // No exception is configured for the delegate – it should accept the call.
        socket.setEnabledProtocols(protocols);
        // Verify that the delegate received exactly the same array.
        verify(mockDelegate).setEnabledProtocols(eq(protocols));
        verifyNoMoreInteractions(mockDelegate);
    }
}
