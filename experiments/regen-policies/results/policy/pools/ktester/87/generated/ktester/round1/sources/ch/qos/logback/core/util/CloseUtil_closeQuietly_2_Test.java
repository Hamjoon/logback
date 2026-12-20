import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.net.ServerSocket;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CloseUtil_closeQuietly_2_Test {

    // injected by Mockito
    @Mock
    ServerSocket mockServerSocket;

    class NoOpServerSocket extends ServerSocket {

        NoOpServerSocket() throws IOException {
            // bind to an ephemeral port; safe for unit test
            super(0);
        }

        @Override
        public void close() {
            // intentionally no‑op
        }
    }

    /**
     * A concrete {@link ServerSocket} subclass that overrides {@code close()}
     * with a no‑op implementation. Used to verify that {@code closeQuietly}
     * still calls {@code close()} exactly once.
     */
//     class NoOpServerSocket extends ServerSocket {

        NoOpServerSocket() throws IOException {
            // bind to an ephemeral port; safe for unit test
            super(0);
        }

        @Override
        public void close() {
            // intentionally no‑op
        }
    }

//     class NoOpServerSocket extends ServerSocket {

        NoOpServerSocket() throws IOException {
            // bind to an ephemeral port; safe for unit test
            super(0);
        }

        @Override
        public void close() {
            // intentionally no‑op
        }
    }

    // intentionally no‑op
    @AfterEach
    void teardownAfterEach() {
        // Resetting the mock is optional; MockitoExtension does it automatically
        reset(mockServerSocket);
    }

    /**
     * Supplies the arguments for {@link #closeQuietly_invokesCloseExactlyOnce}.
     *
     * <p>Two scenarios:
     * <ul>
     *   <li>A successful mock socket.</li>
     *   <li>A mock socket whose {@code close()} throws an {@link IOException}.</li>
     * </ul>
     */
    private static Stream<Arguments> provideSocketsForSingleCloseVerification() throws IOException {
        // Successful mock
        ServerSocket successMock = mock(ServerSocket.class);
        // Mock that throws IOException on close
        ServerSocket ioExceptionMock = mock(ServerSocket.class);
        doThrow(new IOException("simulated IO error")).when(ioExceptionMock).close();
        return Stream.of(Arguments.of("Success case – close() completes normally", successMock), Arguments.of("IOException case – close() throws IOException (swallowed)", ioExceptionMock));
    }

//     @Test
//     void closeQuietly_nullArgumentDoesNothing() {
//         // given
//         ServerSocket nullSocket = null;
//         // when / then
//         assertDoesNotThrow(() -> CloseUtil.closeQuietly(nullSocket));
//         // No interaction to verify because the argument is null
//     }

//     @Test
//     void closeQuietly_callsCloseOnServerSocket() throws IOException {
//         // given
//         // mockServerSocket is already a mock; no extra stubbing required
//         // when
//         CloseUtil.closeQuietly(mockServerSocket);
//         // then
//         verify(mockServerSocket, times(1)).close();
//     }

//     @Test
//     void closeQuietly_swallowsIOException() throws IOException {
//         // given
//         doThrow(new IOException("simulated IO error")).when(mockServerSocket).close();
//         // when / then
//         assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockServerSocket));
//         // verify that close() was indeed invoked despite the exception
//         verify(mockServerSocket, times(1)).close();
//     }

    /**
     * Verifies that an unchecked {@link RuntimeException} thrown by {@code close()}
     * is **not** swallowed by {@code closeQuietly} and propagates to the caller.
     */
//     @Test
//     void closeQuietly_propagatesRuntimeException() throws IOException {
//         // given
//         RuntimeException runtimeEx = new IllegalStateException("simulated runtime error");
//         doThrow(runtimeEx).when(mockServerSocket).close();
//         // when / then
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> CloseUtil.closeQuietly(mockServerSocket));
//         assertSame(runtimeEx, thrown);
//         verify(mockServerSocket, times(1)).close();
//     }

    /**
     * Verifies that an {@link Error} thrown by {@code close()} is also propagated.
     */
//     @Test
//     void closeQuietly_propagatesError() throws IOException {
//         // given
//         Error error = new AssertionError("simulated error");
//         doThrow(error).when(mockServerSocket).close();
//         // when / then
//         AssertionError thrown = assertThrows(AssertionError.class, () -> CloseUtil.closeQuietly(mockServerSocket));
//         assertSame(error, thrown);
//         verify(mockServerSocket, times(1)).close();
//     }

    /**
     * Parameterized test that ensures {@code close()} is invoked exactly once,
     * regardless of whether it succeeds or throws an {@link IOException}.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideSocketsForSingleCloseVerification")
//     void closeQuietly_invokesCloseExactlyOnce(String description, ServerSocket socket) {
//         // when
//         assertDoesNotThrow(() -> CloseUtil.closeQuietly(socket));
//         // then
//         if (mockingDetails(socket).isMock()) {
//             verify(socket, times(1)).close();
//         } else {
//             // Spy on the custom subclass to verify invocation count.
//             ServerSocket spy = spy(socket);
//             // Re‑invoke the method on the spy to capture the call.
//             assertDoesNotThrow(() -> CloseUtil.closeQuietly(spy));
//             verify(spy, times(1)).close();
//         }
//     }

    /**
     * Tests handling of a {@link ServerSocket} subclass that overrides {@code close()}
     * with a no‑op implementation. The utility should still call {@code close()}
     * exactly once and not throw any exception.
     */
//     @Test
//     void closeQuietly_handlesSubclassWithNoOpClose() throws IOException {
//         // given: a concrete subclass that overrides close() to do nothing
//         class NoOpServerSocket extends ServerSocket {
// 
//             NoOpServerSocket() throws IOException {
//                 // bind to an ephemeral port; safe for unit test
//                 super(0);
//             }
// 
//             @Override
//             public void close() {
//                 // intentionally no‑op
//             }
//         }
//         ServerSocket noOpSocket = new NoOpServerSocket();
//         // Spy to verify that close() was indeed called once
//         ServerSocket spySocket = spy(noOpSocket);
//         // when / then
//         assertDoesNotThrow(() -> CloseUtil.closeQuietly(spySocket));
//         verify(spySocket, times(1)).close();
//     }
}