package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.net.ServerSocket;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CloseUtil_closeQuietly_2_Test {

    @Test
    void shouldDoNothingWhenServerSocketIsNull() {
        assertDoesNotThrow(() -> CloseUtil.closeQuietly((ServerSocket) null));
    }

    @Test
    void shouldCloseServerSocketWhenNotNull() throws IOException {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        // Act
        CloseUtil.closeQuietly(mockServerSocket);
        // Assert
        verify(mockServerSocket, times(1)).close();
    }

    @Test
    void shouldSuppressIOExceptionFromClose() throws IOException {
        ServerSocket mockServerSocket = mock(ServerSocket.class);
        doThrow(new IOException("simulated IO error")).when(mockServerSocket).close();
        // Act / Assert
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockServerSocket));
        // Verify that close() was still invoked
        verify(mockServerSocket, times(1)).close();
    }

    @Test
    void shouldCloseRealServerSocket() throws IOException {
        // Create a real ServerSocket bound to an ephemeral port
        ServerSocket realSocket = new ServerSocket(0);
        assertFalse(realSocket.isClosed(), "Pre‑condition: socket must be open");
        // Act – the method under test should close the socket quietly
        CloseUtil.closeQuietly(realSocket);
        // Assert – the socket is now closed and no exception was thrown
        assertTrue(realSocket.isClosed(), "Socket should be closed after closeQuietly");
    }

    @Test
    void shouldHandleAlreadyClosedServerSocketGracefully() throws IOException {
        // Create and immediately close a real ServerSocket
        ServerSocket alreadyClosed = new ServerSocket(0);
        alreadyClosed.close();
        assertTrue(alreadyClosed.isClosed(), "Pre‑condition: socket must already be closed");
        // Act – calling closeQuietly on an already‑closed socket must not throw
        assertDoesNotThrow(() -> CloseUtil.closeQuietly(alreadyClosed));
        // Assert – the socket remains closed
        assertTrue(alreadyClosed.isClosed(), "Socket should remain closed");
    }

    @Test
    void shouldPropagateRuntimeExceptionFromClose() throws IOException {
        ServerSocket mockSocket = mock(ServerSocket.class);
        RuntimeException runtimeEx = new RuntimeException("simulated runtime error");
        doThrow(runtimeEx).when(mockSocket).close();
        // Act & Assert – the unchecked exception must bubble up
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> CloseUtil.closeQuietly(mockSocket), "RuntimeException should not be swallowed");
        assertSame(runtimeEx, thrown, "The same RuntimeException instance should be re‑thrown");
    }

    @Test
    void shouldPropagateSecurityExceptionFromClose() throws IOException {
        ServerSocket mockSocket = mock(ServerSocket.class);
        SecurityException securityEx = new SecurityException("simulated security error");
        doThrow(securityEx).when(mockSocket).close();
        // Act & Assert – the unchecked exception must bubble up
        SecurityException thrown = assertThrows(SecurityException.class, () -> CloseUtil.closeQuietly(mockSocket), "SecurityException should not be swallowed");
        assertSame(securityEx, thrown, "The same SecurityException instance should be re‑thrown");
    }
}
