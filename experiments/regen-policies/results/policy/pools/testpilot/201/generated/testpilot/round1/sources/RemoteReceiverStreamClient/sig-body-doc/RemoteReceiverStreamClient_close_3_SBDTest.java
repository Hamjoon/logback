package ch.qos.logback.core.net.server;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import java.lang.reflect.Field;
import java.net.Socket;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class RemoteReceiverStreamClient_close_3_SBDTest {

    @Test
    public void testClose() throws Exception {
        // -----------------------------------------------------------------
        // 1) When the internal socket is null the method must simply return
        // -----------------------------------------------------------------
        RemoteReceiverStreamClient clientWithNullSocket = new RemoteReceiverStreamClient(new ContextAwareBase(), null);
        // the socket field is already null – just invoke close and ensure no exception is thrown
        clientWithNullSocket.close();

        // -----------------------------------------------------------------
        // 2) When the internal socket is non‑null the socket must be closed
        // -----------------------------------------------------------------
        // create a mock Socket that we can verify against
        Socket mockSocket = mock(Socket.class);

        // instantiate the client with a dummy (null) socket – we will replace it via reflection
        RemoteReceiverStreamClient clientWithMockSocket = new RemoteReceiverStreamClient(new ContextAwareBase(), null);

        // inject the mock socket into the private 'socket' field
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(clientWithMockSocket, mockSocket);

        // invoke the method under test
        clientWithMockSocket.close();

        // verify that CloseUtil.closeQuietly ultimately called Socket.close()
        verify(mockSocket, times(1)).close();
    }
}
