package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_stop_3_SBDTest {

    @Test
    public void testStop() throws Exception {
        // Mock the ServerSocket that the runner uses as its listener
        ServerSocket mockListener = mock(ServerSocket.class);
        // Mock a client that should be closed by the stop() logic
        Client mockClient = mock(Client.class);

        // Create a concrete instance of ConcurrentServerRunner via an anonymous subclass
        ConcurrentServerRunner runner = Mockito.spy(new ConcurrentServerRunner() {
            @Override
            protected void accept(ConcurrentServerRunner.ClientVisitor visitor) throws IOException {
                // No‑op for the test – the real behaviour is stubbed below
            }
        });

        // Inject the mocked listener into the private field 'listener' of the runner
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // Prepare the internal client collection so that stop() can iterate over it
        Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Client> clientSet = (Set<Client>) clientsField.get(runner);
        if (clientSet == null) {
            clientSet = Collections.synchronizedSet(new HashSet<>());
            clientsField.set(runner, clientSet);
        }
        clientSet.add(mockClient);

        // Stub the accept method so that it invokes the visitor on our mock client
        doAnswer(invocation -> {
            // The visitor is a raw type because we are using a raw ConcurrentServerRunner
            ConcurrentServerRunner.ClientVisitor visitor = (ConcurrentServerRunner.ClientVisitor) invocation.getArgument(0);
            visitor.visit(mockClient);
            return null;
        }).when(runner).accept(any());

        // Call the method under test
        runner.stop();

        // Verify that the listener was closed exactly once
        verify(mockListener, times(1)).close();

        // Verify that the client was closed exactly once
        verify(mockClient, times(1)).close();
    }
}
