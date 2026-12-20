package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Tests the {@code accept(ClientVisitor<T>)} method of {@link ConcurrentServerRunner}.
 */
public class ConcurrentServerRunner_accept_4_SDTest {

    @Test
    public void testAccept() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock a ServerSocket that will return a mocked client Socket.
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockClientSocket = Mockito.mock(Socket.class);
        Mockito.when(mockServerSocket.accept()).thenReturn(mockClientSocket);

        // Mock a ClientVisitor that will receive the client socket.
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.ClientVisitor<Socket> mockVisitor =
                (ConcurrentServerRunner.ClientVisitor<Socket>) Mockito.mock(ConcurrentServerRunner.ClientVisitor.class);

        // Create a runner instance (port is irrelevant because we replace the socket).
        ConcurrentServerRunner<Socket> runner = new ConcurrentServerRunner<>(0);

        // Inject the mocked ServerSocket into the runner via reflection.
        Field serverSocketField = ConcurrentServerRunner.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(runner, mockServerSocket);

        // ----- Act -----------------------------------------------------------
        runner.accept(mockVisitor);

        // ----- Assert --------------------------------------------------------
        // Verify that the visitor's visit method was invoked exactly once with the mocked client socket.
        Mockito.verify(mockVisitor, Mockito.times(1)).visit(mockClientSocket);
    }
}
