package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests for {@link RemoteReceiverStreamClient#close()}.
 *
 * The original test failed because {@link RemoteReceiverStreamClient} does not have a
 * no‑argument constructor.  The class provides two constructors:
 *
 * <ul>
 *   <li>RemoteReceiverStreamClient(String, Socket)</li>
 *   <li>RemoteReceiverStreamClient(String, OutputStream)</li>
 * </ul>
 *
 * For the purpose of this test we instantiate the client with the
 * {@code (String, Socket)} constructor, passing {@code null} for the socket.
 * The private {@code socket} field is then manipulated via reflection to
 * simulate the different states required by the test.
 */
public class RemoteReceiverStreamClient_close_3_SBTest {

    @Test
    public void testClose() throws Exception {
        // -----------------------------------------------------------------
        // 1) Create the client instance using the (String, Socket) ctor.
        //    The socket argument is initially null – we will replace it later
        //    via reflection.
        // -----------------------------------------------------------------
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", null);

        // Access the private 'socket' field via reflection
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);

        // -----------------------------------------------------------------
        // 2) When socket is null, close() should simply return without error.
        // -----------------------------------------------------------------
        socketField.set(client, null);
        // No exception should be thrown
        client.close();

        // -----------------------------------------------------------------
        // 3) When socket is non‑null, close() must delegate to CloseUtil,
        //    which ultimately calls Socket.close().
        // -----------------------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        socketField.set(client, mockSocket);

        client.close();

        // Verify that the socket's close method was invoked exactly once
        Mockito.verify(mockSocket, Mockito.times(1)).close();
    }
}
