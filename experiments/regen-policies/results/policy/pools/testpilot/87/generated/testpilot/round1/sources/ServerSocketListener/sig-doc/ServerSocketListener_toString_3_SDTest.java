package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.ServerSocket;

public class ServerSocketListener_toString_3_SDTest {

    @Test
    public void testToString() throws Exception {
        ServerSocket serverSocket = null;
        try {
            // create a real ServerSocket on an ephemeral port
            serverSocket = new ServerSocket(0);
            int port = serverSocket.getLocalPort();

            // instantiate ServerSocketListener via reflection (no‑arg constructor)
            Constructor<ServerSocketListener> ctor = ServerSocketListener.class
                    .getDeclaredConstructor();
            ctor.setAccessible(true);
            ServerSocketListener listener = ctor.newInstance();

            // inject the ServerSocket, port and a thread name via reflection
            Field ssField = ServerSocketListener.class.getDeclaredField("serverSocket");
            ssField.setAccessible(true);
            ssField.set(listener, serverSocket);

            Field portField = ServerSocketListener.class.getDeclaredField("port");
            portField.setAccessible(true);
            portField.setInt(listener, port);

            Field nameField = ServerSocketListener.class.getDeclaredField("threadName");
            nameField.setAccessible(true);
            nameField.set(listener, "test-thread");

            // invoke toString()
            String result = listener.toString();

            // basic sanity checks – not null and contains expected fragments
            assertNotNull("toString() must not return null", result);
            assertThat(result, Matchers.containsString("ServerSocketListener"));
            assertThat(result, Matchers.containsString(Integer.toString(port)));
            assertThat(result, Matchers.containsString("test-thread"));
        } finally {
            // ensure the socket is closed even if the test fails
            CloseUtil.closeQuietly(serverSocket);
        }
    }
}
