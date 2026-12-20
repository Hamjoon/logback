package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ConcurrentServerRunner.ClientVisitor;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_stop_3_SBDTest {

    @Test
    public void testStop() throws Exception {
        // Mock the ServerSocket that the runner uses as its listener
        ServerSocket mockListener = mock(ServerSocket.class);
        // Mock a client socket that should be closed by the stop() logic
        Socket mockClient = mock(Socket.class);

        // Create a real instance of ConcurrentServerRunner and spy on it
        ConcurrentServerRunner runner = Mockito.spy(new ConcurrentServerRunner());

        // Inject the mocked listener into the private field 'listener' of the runner
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // Stub the accept method so that it invokes the visitor on our mock client
        doAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            ClientVisitor<Socket> visitor = (ClientVisitor<Socket>) invocation.getArgument(0);
            visitor.visit(mockClient);
            return null;
        }).when(runner).accept(Mockito.any());

        // Call the method under test
        runner.stop();

        // Verify that the listener was closed exactly once
        verify(mockListener, times(1)).close();

        // Verify that the client was closed exactly once
        verify(mockClient, times(1)).close();
    }
}
