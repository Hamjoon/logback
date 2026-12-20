package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class ServerSocketListener_close_Test {

    /**
     * Mocked ServerSocket that will be passed to the listener.
     */
    @Mock
    ServerSocket mockServerSocket;

    /**
     * Concrete implementation of the abstract {@link ServerSocketListener}.
     */
//     private ServerSocketListener<Object> listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a minimal concrete subclass that satisfies the abstract contract.
//         listener = new ServerSocketListener<Client>(mockServerSocket) {

            @Override
            public Client acceptClient() throws IOException {
                // Not needed for the close() tests.
                throw new UnsupportedOperationException("acceptClient not used");
            }

            @Override
            protected Client createClient(String id, java.net.Socket socket) throws IOException {
                // Not needed for the close() tests.
                throw new UnsupportedOperationException("createClient not used");
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockServerSocket);
    }

    @Test
    void close_shouldInvokeServerSocketCloseExactlyOnce() throws Exception {
        // When
        listener.close();
        // Then
        verify(mockServerSocket, times(1)).close();
        verifyNoMoreInteractions(mockServerSocket);
    }

    @Test
    void close_shouldSilentlyIgnoreIOExceptionFromServerSocketClose() throws Exception {
        // Arrange: make the mock throw an IOException when close() is called.
        doThrow(new IOException("simulated I/O error")).when(mockServerSocket).close();
        // When – the method under test must not propagate the exception.
        assertDoesNotThrow(() -> listener.close());
        // Then – verify that close() was still invoked.
        verify(mockServerSocket, times(1)).close();
    }

    @Test
    void close_idempotentMultipleCalls() throws Exception {
        // Call close() twice.
        listener.close();
        listener.close();
        // Verify that close() on the ServerSocket was invoked twice.
        verify(mockServerSocket, times(2)).close();
        verifyNoMoreInteractions(mockServerSocket);
    }

    @Test
    void close_whenInternalServerSocketIsNull_shouldNotThrow() throws Exception {
        // Use reflection to set the private field to null.
        Field field = ServerSocketListener.class.getDeclaredField("serverSocket");
        field.setAccessible(true);
        field.set(listener, null);
        // The method should complete without throwing NPE.
        assertDoesNotThrow(() -> listener.close());
    }

    @Test
    void close_propagatesRuntimeExceptionFromServerSocketClose() throws Exception {
        RuntimeException runtimeEx = new RuntimeException("runtime failure");
        doThrow(runtimeEx).when(mockServerSocket).close();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> listener.close());
        assertSame(runtimeEx, thrown);
    }

    @Test
    void close_propagatesErrorFromServerSocketClose() throws Exception {
        AssertionError error = new AssertionError("assertion error");
        doThrow(error).when(mockServerSocket).close();
        AssertionError thrown = assertThrows(AssertionError.class, () -> listener.close());
        assertSame(error, thrown);
    }

    @Test
    void close_propagatesSecurityExceptionFromServerSocketClose() throws Exception {
        SecurityException secEx = new SecurityException("security violation");
        doThrow(secEx).when(mockServerSocket).close();
        SecurityException thrown = assertThrows(SecurityException.class, () -> listener.close());
        assertSame(secEx, thrown);
    }
}