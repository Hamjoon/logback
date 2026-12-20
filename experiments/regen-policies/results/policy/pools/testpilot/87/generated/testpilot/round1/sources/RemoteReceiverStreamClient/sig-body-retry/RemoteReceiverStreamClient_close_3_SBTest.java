package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

import static org.junit.Assert.*;

public class RemoteReceiverStreamClient_close_3_SBTest {

    @Test
    public void testClose() throws Exception {
        // -------------------------------------------------
        // 0) Prepare a mock socket and create the client
        // -------------------------------------------------
        Socket mockSocket = Mockito.mock(Socket.class);
        // RemoteReceiverStreamClient does not have a no‑arg constructor.
        // Use the (String, Socket) constructor – the name is irrelevant for this test.
        RemoteReceiverStreamClient client = new RemoteReceiverStreamClient("test-client", mockSocket);

        // Access the private 'socket' field via reflection (needed for the second scenario)
        Field socketField = RemoteReceiverStreamClient.class.getDeclaredField("socket");
        socketField.setAccessible(true);

        // -------------------------------------------------
        // 1) When socket is non‑null, close() should close it
        // -------------------------------------------------
        client.close();

        // verify that the socket's close() method was called exactly once
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // -------------------------------------------------
        // 2) When socket is null, close() should be a no‑op
        // -------------------------------------------------
        // reset interactions on the mock to isolate the second scenario
        Mockito.reset(mockSocket);

        // set the socket field to null
        socketField.set(client, null);

        // invoke close() again – should not throw and must not interact with the mock
        client.close();

        // ensure no interaction with the mock socket occurred
        Mockito.verifyNoInteractions(mockSocket);
    }
}
