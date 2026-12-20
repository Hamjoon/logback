package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.ServerSocket;

/**
 * Fixed test for {@link ServerSocketListener#toString()}.
 *
 * The original test failed because {@code ServerSocketListener} does not provide a
 * no‑argument constructor.  Logback's {@code ServerSocketListener} offers a
 * constructor that accepts the listening port (and optionally a thread name).
 * This test now uses that constructor, injects a real {@link ServerSocket}
 * instance via reflection and verifies that the {@code toString()} output
 * contains the expected information.
 */
public class ServerSocketListener_toString_3_SDTest {

    @Test
    public void testToString() throws Exception {
        ServerSocket serverSocket = null;
        try {
            // 1️⃣ Create a real ServerSocket on an ephemeral port.
            serverSocket = new ServerSocket(0);
            int port = serverSocket.getLocalPort();

            // 2️⃣ Obtain the (int, String) constructor of ServerSocketListener.
            Constructor<ServerSocketListener> ctor =
                    ServerSocketListener.class.getDeclaredConstructor(int.class, String.class);
            ctor.setAccessible(true);

            // 3️⃣ Instantiate the listener with the same port and a custom thread name.
            ServerSocketListener listener = ctor.newInstance(port, "test-thread");

            // 4️⃣ Inject the previously created ServerSocket into the listener.
            Field ssField = ServerSocketListener.class.getDeclaredField("serverSocket");
            ssField.setAccessible(true);
            ssField.set(listener, serverSocket);

            // 5️⃣ Invoke toString() and perform sanity checks.
            String result = listener.toString();

            assertNotNull("toString() must not return null", result);
            assertThat(result, Matchers.containsString("ServerSocketListener"));
            assertThat(result, Matchers.containsString(Integer.toString(port)));
            assertThat(result, Matchers.containsString("test-thread"));
        } finally {
            // 6️⃣ Ensure the socket is closed even if the test fails.
            CloseUtil.closeQuietly(serverSocket);
        }
    }
}
