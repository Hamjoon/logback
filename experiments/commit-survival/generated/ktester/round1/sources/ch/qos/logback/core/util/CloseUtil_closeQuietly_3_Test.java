package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.Socket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.EOFException;
import java.net.SocketException;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
// allows non‑static @MethodSource methods
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class CloseUtil_closeQuietly_3_Test {

    @Mock
    Socket // injected by Mockito
    mockSocket;

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test contamination
        reset(mockSocket);
    }

//     static Stream<Arguments> ioExceptionSubclassScenarios() {
//         return Stream.of(arguments("SocketException is swallowed", (Runnable) () -> doThrow(new SocketException("socket error")).when(mockSocket).close(), null), arguments("EOFException is swallowed", (Runnable) () -> doThrow(new EOFException("eof")).when(mockSocket).close(), null));
//     }

//     static Stream<Arguments> uncheckedAndErrorScenarios() {
//         return Stream.of(arguments("RuntimeException propagates", (Runnable) () -> doThrow(new RuntimeException("runtime")).when(mockSocket).close(), RuntimeException.class), arguments("IllegalStateException propagates", (Runnable) () -> doThrow(new IllegalStateException("illegal state")).when(mockSocket).close(), IllegalStateException.class), arguments("AssertionError propagates", (Runnable) () -> doThrow(new AssertionError("assertion")).when(mockSocket).close(), AssertionError.class), arguments("OutOfMemoryError propagates", (Runnable) () -> doThrow(new OutOfMemoryError("oom")).when(mockSocket).close(), OutOfMemoryError.class));
//     }

    @Test
    @DisplayName("closeQuietly should do nothing when socket is null")
    void closeQuietly_nullSocket() {
        assertDoesNotThrow(() -> CloseUtil.closeQuietly((Socket) null));
        // No interaction to verify because the argument is null
    }

    @Test
    @DisplayName("closeQuietly should close the socket when no exception is thrown")
    void closeQuietly_successfulClose() throws IOException {
        // Arrange: mockSocket.close() does nothing (default behavior)
        // Act & Assert
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockSocket));
        // Verify that close() was indeed invoked once
        verify(mockSocket, times(1)).close();
    }

    @Test
    @DisplayName("closeQuietly should swallow IOException thrown by socket.close()")
    void closeQuietly_closeThrowsIOException() throws IOException {
        // Arrange
        doThrow(new IOException("simulated IO error")).when(mockSocket).close();
        // Act & Assert: the method must not propagate the exception
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockSocket));
        // Verify that close() was indeed invoked
        verify(mockSocket, times(1)).close();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("ioExceptionSubclassScenarios")
    @DisplayName("closeQuietly should swallow IOException subclasses")
    void closeQuietly_ioExceptionSubclasses(String description, Runnable stub, Class<? extends Throwable> expectedException) {
        // Arrange: configure the mock according to the scenario
        stub.run();
        // Act & Assert: no exception must be propagated
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockSocket));
        // Verify that close() was invoked exactly once
        verify(mockSocket, times(1)).close();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("uncheckedAndErrorScenarios")
    @DisplayName("closeQuietly should propagate unchecked exceptions and Errors")
    void closeQuietly_uncheckedAndErrorScenarios(String description, Runnable stub, Class<? extends Throwable> expectedException) {
        // Arrange: configure the mock to throw the specified unchecked exception / error
        stub.run();
        // Act & Assert: the exact exception type must be propagated
        assertThrows(expectedException, () -> CloseUtil.closeQuietly(mockSocket));
        // Verify that close() was invoked exactly once before bubbling up
        verify(mockSocket, times(1)).close();
    }
}