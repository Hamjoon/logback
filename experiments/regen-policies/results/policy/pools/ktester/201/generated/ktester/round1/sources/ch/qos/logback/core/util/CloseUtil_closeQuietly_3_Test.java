package ch.qos.logback.core.util;

import java.io.IOException;
import java.net.Socket;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CloseUtil_closeQuietly_3_Test {

    @Mock
    Socket // injected by MockitoExtension
    mockSocket;

    @Test
    void closeQuietly_NullSocket_DoesNothing() {
        // given: a null socket
        Socket nullSocket = null;
        // when / then: method should simply return without throwing
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(nullSocket));
    }

    @Test
    void closeQuietly_ValidSocket_ClosesSuccessfully() throws IOException {
        // given: a mock socket whose close() completes normally
        // (mockSocket is already injected)
        // when
        CloseUtil.closeQuietly(mockSocket);
        // then: close() must be invoked exactly once and no exception propagates
        verify(mockSocket, times(1)).close();
    }

    @Test
    void closeQuietly_SocketThrowsIOException_IsHandledSilently() throws IOException {
        // given: a mock socket that throws IOException on close()
        doThrow(new IOException("simulated failure")).when(mockSocket).close();
        // when / then: the utility method must not propagate the exception
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockSocket));
        // and: close() should have been invoked exactly once
        verify(mockSocket, times(1)).close();
    }

    /* -------------------------------------------------------------
     * Group: Unchecked Exception on Close
     * ------------------------------------------------------------- */
    @Test
    void closeQuietly_SocketThrowsRuntimeException_Propagates() throws IOException {
        // given: a mock socket that throws a RuntimeException on close()
        RuntimeException runtimeEx = new RuntimeException("runtime failure");
        doThrow(runtimeEx).when(mockSocket).close();
        // when / then: the RuntimeException must propagate out of the utility method
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> CloseUtil.closeQuietly(mockSocket));
        assertSame(runtimeEx, thrown, "The same RuntimeException instance should be propagated");
        // verify that close() was indeed called
        verify(mockSocket, times(1)).close();
    }

    /* -------------------------------------------------------------
     * Group: Error on Close
     * ------------------------------------------------------------- */
    @Test
    void closeQuietly_SocketThrowsError_Propagates() throws IOException {
        // given: a mock socket that throws an Error on close()
        Error error = new AssertionError("assertion failure");
        doThrow(error).when(mockSocket).close();
        // when / then: the Error must propagate unchanged
        Error thrown = assertThrows(Error.class, () -> CloseUtil.closeQuietly(mockSocket));
        assertSame(error, thrown, "The same Error instance should be propagated");
        // verify that close() was indeed called
        verify(mockSocket, times(1)).close();
    }

    /* -------------------------------------------------------------
     * Group: Close Called Exactly Once
     * ------------------------------------------------------------- */
    @Test
    void closeQuietly_CloseCalledExactlyOnce() throws IOException {
        // given: a fresh mock socket (no prior interactions)
        // when
        CloseUtil.closeQuietly(mockSocket);
        // then: close() must be called exactly once and no further interactions
        verify(mockSocket, times(1)).close();
        verifyNoMoreInteractions(mockSocket);
    }

    /* -------------------------------------------------------------
     * Group: Close on Already Closed Socket
     * ------------------------------------------------------------- */
    @Test
    void closeQuietly_AlreadyClosedSocket_ClosesWithoutException() throws IOException {
        // given: a mock socket that represents an already‑closed socket.
        // The behaviour of close() is the same as a normal socket (no exception).
        // No special stubbing is required because the default is a no‑op.
        // when
        CloseUtil.closeQuietly(mockSocket);
        // then: close() should still be invoked once and no exception should be thrown
        verify(mockSocket, times(1)).close();
    }
}
