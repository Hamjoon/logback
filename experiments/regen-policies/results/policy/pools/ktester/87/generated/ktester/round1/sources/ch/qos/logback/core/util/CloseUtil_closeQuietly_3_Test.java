package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.Socket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CloseUtil_closeQuietly_3_Test {

    @Mock
    Socket // injected by Mockito
    mockSocket;

    /**
     * Supplies unchecked throwables required by the JSON test cases:
     * <ul>
     *   <li>RuntimeException</li>
     *   <li>SecurityException (subclass of RuntimeException)</li>
     *   <li>AssertionError (subclass of Error, but we treat it as RuntimeException for the test signature)</li>
     * </ul>
     *
     * @return a stream of arguments wrapping the unchecked throwable.
     */
    static Stream<RuntimeException> uncheckedThrowablesProvider() {
        return Stream.of(new RuntimeException("simulated runtime exception"), new SecurityException("simulated security exception"), // AssertionError is an Error, not a RuntimeException; we wrap it in a RuntimeException
        // to keep the method signature simple. The test still verifies propagation.
        new RuntimeException(new AssertionError("simulated error")));
    }

    @Test
    @DisplayName("closeQuietly should do nothing when socket is null")
    void closeQuietly_NullSocket_DoesNothing() {
        assertDoesNotThrow(() -> CloseUtil.closeQuietly((Socket) null));
        // No interaction to verify because the argument is null
    }

    @Test
    @DisplayName("closeQuietly should close the socket when close succeeds")
    void closeQuietly_SocketCloseSucceeds() throws IOException {
        // Arrange: mockSocket is a normal mock; close() does nothing by default
        // Act
        CloseUtil.closeQuietly(mockSocket);
        // Assert
        verify(mockSocket, times(1)).close();
    }

    @Test
    @DisplayName("closeQuietly should swallow IOException thrown by socket.close()")
    void closeQuietly_SocketCloseThrowsIOException() throws IOException {
        // Arrange
        doThrow(new IOException("simulated IO error")).when(mockSocket).close();
        // Act & Assert: method must not propagate the exception
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockSocket));
        // Verify that close() was still invoked
        verify(mockSocket, times(1)).close();
    }

    /* --------------------------------------------------------------
     *  Additional test: verify close() is called exactly once even if
     *  the socket is already in a closed state (the mock records calls).
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("closeQuietly invokes close() exactly once regardless of socket state")
    void closeQuietly_InvokesCloseExactlyOnce()throws Exception {
        // Arrange: mockSocket does nothing on close()
        // Act
        CloseUtil.closeQuietly(mockSocket);
        // Assert: close() must have been called once
        verify(mockSocket, times(1)).close();
    }

    /* --------------------------------------------------------------
     *  Unchecked throwables – they must propagate.
     *  Parameterized test to avoid duplication.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => throwable={0}")
    @MethodSource("uncheckedThrowablesProvider")
    @DisplayName("closeQuietly propagates unchecked throwables")
    void closeQuietly_UncheckedThrowablePropagation(RuntimeException uncheckedException) throws IOException {
        // Arrange: configure mock to throw the supplied unchecked exception
        doThrow(uncheckedException).when(mockSocket).close();
        // Act & Assert: the same exception must be propagated
        RuntimeException thrown = assertThrows(uncheckedException.getClass(), () -> CloseUtil.closeQuietly(mockSocket), "Expected the unchecked throwable to propagate");
        // The thrown exception should be the same instance (or at least same type/message)
        assertEquals(uncheckedException.getMessage(), thrown.getMessage());
        // Verify that close() was indeed invoked before the exception escaped
        verify(mockSocket, times(1)).close();
    }

    /* --------------------------------------------------------------
     *  Separate test for a direct Error (e.g., AssertionError) to ensure
     *  that non‑RuntimeException throwables also propagate.
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("closeQuietly propagates an Error (e.g., AssertionError)")
    void closeQuietly_PropagatesError()throws Exception {
        // Arrange
        AssertionError error = new AssertionError("simulated assertion error");
        doThrow(error).when(mockSocket).close();
        // Act & Assert
        AssertionError thrown = assertThrows(AssertionError.class, () -> CloseUtil.closeQuietly(mockSocket), "Error should propagate unchanged");
        assertSame(error, thrown);
        verify(mockSocket, times(1)).close();
    }
}