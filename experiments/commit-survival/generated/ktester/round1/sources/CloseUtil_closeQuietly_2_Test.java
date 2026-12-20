package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.ServerSocket;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CloseUtil_closeQuietly_2_Test {

    @Mock
    ServerSocket // injected by Mockito
    mockServerSocket;

    /**
     * Provides unchecked exceptions that should be *propagated* by the method.
     */
    private static Stream<Arguments> uncheckedExceptionProvider() {
        return Stream.of(Arguments.of(SecurityException.class, new SecurityException("forced security")), Arguments.of(RuntimeException.class, new RuntimeException("forced runtime")));
    }

    @Test
    void closeQuietly_givenNullServerSocket_doesNothing() {
        // given
        ServerSocket nullSocket = null;
        // when / then – method must not throw any exception
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(nullSocket));
        // No interaction to verify – method should simply return
    }

    @Test
    void closeQuietly_givenServerSocketClosesSuccessfully_invokesCloseOnce() throws IOException {
        // given – mockServerSocket is a fresh Mockito mock
        // when
        CloseUtil.closeQuietly(mockServerSocket);
        // then – verify exactly one invocation of close()
        verify(mockServerSocket, times(1)).close();
    }

    @Test
    void closeQuietly_givenServerSocketThrowsIOException_catchesException() throws IOException {
        // given – configure mock to throw a checked IOException on close()
        doThrow(new IOException("simulated")).when(mockServerSocket).close();
        // when / then – the utility must swallow the exception
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockServerSocket));
        // verify that close() was still attempted exactly once
        verify(mockServerSocket, times(1)).close();
    }

    @Test
    void closeQuietly_givenRealServerSocket_closesWithoutException() throws IOException {
        // given – bind to an ephemeral port (port 0) so the OS picks a free one
        ServerSocket realSocket = new ServerSocket(0);
        assertFalse(realSocket.isClosed(), "Socket should be open before calling closeQuietly");
        // when – the utility should close the socket silently
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(realSocket));
        // then – the socket must be closed
        assertTrue(realSocket.isClosed(), "Socket should be closed after closeQuietly");
    }

    @ParameterizedTest(name = "[{index}] closeQuietly throws {0}")
    @MethodSource("uncheckedExceptionProvider")
    void closeQuietly_givenServerSocketThrowsUncheckedException_propagates(Class<? extends Throwable> exceptionClass, RuntimeException exceptionInstance) throws IOException {
        // given – a fresh mock that throws the supplied unchecked exception on close()
        ServerSocket mock = mock(ServerSocket.class);
        doThrow(exceptionInstance).when(mock).close();
        // when / then – the unchecked exception must bubble up unchanged
        Throwable thrown = assertThrows(exceptionClass, () -> CloseUtil.closeQuietly(mock));
        assertSame(exceptionInstance, thrown, "The thrown exception should be the exact instance supplied by the mock");
        verify(mock, times(1)).close();
    }
}
