package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.SocketAddress;

import static org.junit.Assert.*;

public class ServerSocketListener_toString_3_SBTest {

    @Test
    public void testToString() throws Exception {
        // create a listener that binds to an automatically assigned free port (port 0)
        ServerSocketListener listener = new ServerSocketListener(0);
        try {
            // start the listener so that the internal ServerSocket is created and bound
            listener.start();

            // obtain the private ServerSocket instance via reflection
            Field ssField = ServerSocketListener.class.getDeclaredField("serverSocket");
            ssField.setAccessible(true);
            ServerSocket serverSocket = (ServerSocket) ssField.get(listener);
            assertNotNull("ServerSocket should have been created", serverSocket);

            // obtain the expected string by invoking the same utility method used in toString()
            Method socketToString = ServerSocketListener.class
                    .getDeclaredMethod("socketAddressToString", SocketAddress.class);
            socketToString.setAccessible(true);
            SocketAddress localAddress = serverSocket.getLocalSocketAddress();
            String expected = (String) socketToString.invoke(null, localAddress);

            // actual value from the overridden toString()
            String actual = listener.toString();

            // verify that the two strings are identical
            assertEquals("toString() should return the string representation of the local socket address",
                    expected, actual);
        } finally {
            // ensure the underlying ServerSocket is closed even if the test fails
            CloseUtil.closeQuietly(listener);
        }
    }
}
