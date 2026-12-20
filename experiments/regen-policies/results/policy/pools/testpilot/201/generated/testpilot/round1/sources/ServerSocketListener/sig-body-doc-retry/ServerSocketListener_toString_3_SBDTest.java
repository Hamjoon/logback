package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ServerSocketListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetSocketAddress;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class ServerSocketListener_toString_3_SBDTest {

    @Test
    public void testToString() throws Exception {
        // Arrange – create a mock ServerSocket that returns a known SocketAddress
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        InetSocketAddress fakeAddress = new InetSocketAddress("example.com", 9999);
        Mockito.when(mockServerSocket.getLocalSocketAddress()).thenReturn(fakeAddress);

        // Create a ServerSocketListener mock that calls real methods (so toString() is executed)
        ServerSocketListener listener = Mockito.mock(ServerSocketListener.class, Mockito.CALLS_REAL_METHODS);

        // Inject the mock ServerSocket into the private field 'serverSocket'
        Field serverSocketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(listener, mockServerSocket);

        // Act – call the method under test
        String result = listener.toString();

        // Assert – the string representation should be derived from the injected address
        assertEquals("example.com:9999", result);
    }
}
