package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class ServerSocketListener_close_2_SBTest {

    @Test
    public void testClose() throws Exception {
        // Create a listener with a dummy port (no socket is opened until start() is called)
        ServerSocketListener listener = new ServerSocketListener(0);

        // Mock the ServerSocket that the listener will try to close
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Inject the mock into the listener via reflection (the field is package‑private)
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockSocket);

        // Invoke the method under test
        listener.close();

        // Verify that CloseUtil.closeQuietly ultimately called close() on the socket
        Mockito.verify(mockSocket).close();
    }
}
