package ch.qos.logback.core.net.server;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.ServerSocket;
import java.net.SocketAddress;
import java.lang.reflect.Method;

public class ServerSocketListener_toString_3_SBTest {

    @Test
    public void testToString() throws Exception {
        // Create a real ServerSocket bound to an ephemeral port.
        ServerSocket serverSocket = new ServerSocket(0);
        try {
            // ServerSocketListener needs a ServerRunner – we can safely mock it.
            ServerRunner mockRunner = Mockito.mock(ServerRunner.class);

            // Because ServerSocketListener is abstract we create a mock that calls the real
            // constructor and real methods (except those we stub). This gives us a concrete
            // instance without having to implement the abstract members ourselves.
            ServerSocketListener listener = Mockito.mock(
                    ServerSocketListener.class,
                    Mockito.withSettings()
                           .useConstructor(serverSocket, mockRunner)
                           .defaultAnswer(Mockito.CALLS_REAL_METHODS));

            // The toString implementation delegates to the private static helper
            // socketAddressToString(SocketAddress).  Invoke that helper via reflection
            // to obtain the expected value without duplicating its logic.
            Method helper = ServerSocketListener.class
                    .getDeclaredMethod("socketAddressToString", SocketAddress.class);
            helper.setAccessible(true);
            String expected = (String) helper.invoke(null, serverSocket.getLocalSocketAddress());

            // Verify that the listener's toString returns exactly the helper's result.
            assertEquals(expected, listener.toString());
        } finally {
            // Ensure the socket is closed even if the test fails.
            CloseUtil.closeQuietly(serverSocket);
        }
    }
}
