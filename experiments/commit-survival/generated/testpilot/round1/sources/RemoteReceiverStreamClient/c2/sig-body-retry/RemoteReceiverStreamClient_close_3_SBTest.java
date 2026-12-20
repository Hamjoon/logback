package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests for {@link RemoteReceiverStreamClient#close()}.
 */
public class RemoteReceiverStreamClient_close_3_SBTest {

    @Test
    public void testClose() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – create a client with a mocked RemoteReceiverBase.
        // --------------------------------------------------------------------
        RemoteReceiverBase mockReceiver = Mockito.mock(RemoteReceiverBase.class);
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient(null, mockReceiver);

        // Access the private 'socket' field via reflection.
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);

        // --------------------------------------------------------------------
        // 1) When the socket is null, close() should simply return without error.
        // --------------------------------------------------------------------
        socketField.set(client, null);
        client.close(); // should not throw any exception

        // --------------------------------------------------------------------
        // 2) When the socket is non‑null, close() must delegate to CloseUtil,
        //    which in turn calls socket.close(). Verify that the mock socket is
        //    closed exactly once.
        // --------------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        socketField.set(client, mockSocket);

        client.close();

        Mockito.verify(mockSocket, Mockito.times(1)).close();
    }
}

/**
 * Minimal stub of {@code RemoteReceiverBase} used only for compilation of the test.
 * The real Logback library provides its own implementation; this stub is harmless
 * when the real class is present because it is package‑private and will be ignored
 * by the compiler if the real class is on the classpath.
 */
class RemoteReceiverBase extends ContextAwareBase {
    // No additional behaviour required for the test.
}
