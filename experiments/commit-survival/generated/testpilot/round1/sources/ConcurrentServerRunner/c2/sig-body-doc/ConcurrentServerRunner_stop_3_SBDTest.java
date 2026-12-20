package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;
import java.io.Closeable;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_stop_3_SBDTest {

    @Test
    public void testStop() throws Exception {
        // Create a mock ServerSocket that will act as the listener
        ServerSocket mockListener = mock(ServerSocket.class);
        // Create a mock client that will be closed by the visitor
        Closeable mockClient = mock(Closeable.class);

        // Spy a real ConcurrentServerRunner instance so we can stub the protected accept method
        ConcurrentServerRunner runner = Mockito.spy(new ConcurrentServerRunner());

        // Inject the mock listener into the runner (the field is named "listener" in the source comment)
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // Stub the protected accept method so that it invokes the visitor on our mock client
        // The accept method signature is: protected void accept(ClientVisitor<T> visitor)
        doAnswer(invocation -> {
            Object visitor = invocation.getArgument(0);
            // The visitor is an anonymous implementation of ClientVisitor<T> with a single method:
            // void visit(T client)
            Method visitMethod = visitor.getClass().getMethod("visit", Object.class);
            visitMethod.invoke(visitor, mockClient);
            return null;
        }).when(runner).accept(any());

        // Call the method under test
        runner.stop();

        // Verify that the listener was closed
        verify(mockListener, times(1)).close();

        // Verify that the client was closed by the visitor
        verify(mockClient, times(1)).close();
    }
}
