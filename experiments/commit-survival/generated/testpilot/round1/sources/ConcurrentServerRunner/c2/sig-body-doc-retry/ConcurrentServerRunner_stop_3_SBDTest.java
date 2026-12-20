package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_stop_3_SBDTest {

    @Test
    public void testStop() throws Exception {
        // Mock the ServerSocket that the runner will close
        ServerSocket mockListener = mock(ServerSocket.class);
        // Mock a client that the visitor will close
        Closeable mockClient = mock(Closeable.class);

        // Create a concrete (anonymous) subclass of the abstract ConcurrentServerRunner.
        // All abstract methods are given empty implementations because they will be
        // stubbed or are irrelevant for this test.
        ConcurrentServerRunner runner = Mockito.spy(new ConcurrentServerRunner() {
            @Override
            protected void accept(ClientVisitor visitor) {
                // The real behaviour will be stubbed below.
            }

            @Override
            public void run() {
                // No‑op – not used in this test.
            }
        });

        // Inject the mocked listener into the runner (the field name is "listener").
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // Stub the protected accept method so that it invokes the visitor on the mock client.
        doAnswer(invocation -> {
            Object visitor = invocation.getArgument(0);
            // The visitor is an anonymous implementation of ClientVisitor<T> with a single method:
            // void visit(T client)
            Method visitMethod = visitor.getClass().getMethod("visit", Object.class);
            visitMethod.invoke(visitor, mockClient);
            return null;
        }).when(runner).accept(any());

        // Execute the method under test.
        runner.stop();

        // Verify that the listener was closed.
        verify(mockListener, times(1)).close();

        // Verify that the client was closed by the visitor.
        verify(mockClient, times(1)).close();
    }
}
