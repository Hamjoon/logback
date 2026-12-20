package ch.qos.logback.core.net.server;

import org.junit.Test;

import java.lang.reflect.Field;
import java.net.Socket;

import static org.mockito.Mockito.*;

/**
 * Tests the {@link RemoteReceiverStreamClient#close()} method.
 *
 * <p>The original test used a non‑existent constructor
 * {@code RemoteReceiverStreamClient(ContextAwareBase, Socket)}.
 * The actual class only provides constructors that accept a {@code String}
 * (the client name) as the first argument. This fixed version uses the
 * correct constructor signature and keeps the original test logic.</p>
 */
public class RemoteReceiverStreamClient_close_3_SBDTest {

    @Test
    public void testClose() throws Exception {
        // -----------------------------------------------------------------
        // 1) When the internal socket is null the method must simply return
        // -----------------------------------------------------------------
        // use a dummy client name – the actual value is irrelevant for the test
        RemoteReceiverStreamClient clientWithNullSocket = new RemoteReceiverStreamClient("dummy-client", null);
        // the socket field is already null – just invoke close and ensure no exception is thrown
        clientWithNullSocket.close();

        // -----------------------------------------------------------------
        // 2) When the internal socket is non‑null the socket must be closed
        // -----------------------------------------------------------------
        // create a mock Socket that we can verify against
        Socket mockSocket = mock(Socket.class);

        // instantiate the client with a null socket – we will replace it via reflection
        RemoteReceiverStreamClient clientWithMockSocket = new RemoteReceiverStreamClient("dummy-client", null);

        // inject the mock socket into the private 'socket' field
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(clientWithMockSocket, mockSocket);

        // invoke the method under test
        clientWithMockSocket.close();

        // verify that the socket's close() method was called exactly once
        verify(mockSocket, times(1)).close();
    }
}
