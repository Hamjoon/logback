package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ConcurrentServerRunner.ClientVisitor;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_stop_3_SBDTest {

    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a concrete instance of the abstract ConcurrentServerRunner
        //    and spy it so we can stub the protected {@code accept} method.
        // -----------------------------------------------------------------
        ConcurrentServerRunner<Closeable> runner = Mockito.spy(
                new ConcurrentServerRunner<Closeable>() {
                    @Override
                    protected void accept(ClientVisitor<Closeable> visitor) {
                        // No‑op – the real behaviour will be stubbed by the spy.
                    }
                });

        // -----------------------------------------------------------------
        // 2. Mock the listener (a ServerSocket) and inject it into the runner.
        // -----------------------------------------------------------------
        ServerSocket mockListener = mock(ServerSocket.class);
        doNothing().when(mockListener).close();

        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // -----------------------------------------------------------------
        // 3. Prepare a mock client that implements Closeable. The stop()
        //    implementation calls client.close().
        // -----------------------------------------------------------------
        Closeable mockClient = mock(Closeable.class);
        doNothing().when(mockClient).close();

        // -----------------------------------------------------------------
        // 4. Stub the protected accept(...) method so that it invokes the
        //    visitor on our mock client.
        // -----------------------------------------------------------------
        doAnswer(invocation -> {
            Object visitor = invocation.getArgument(0);
            // The visitor implements ClientVisitor<T> with a single method:
            // void visit(T client);
            Method visitMethod = visitor.getClass().getMethod("visit", Object.class);
            visitMethod.invoke(visitor, mockClient);
            return null;
        }).when(runner).accept(Mockito.any());

        // -----------------------------------------------------------------
        // 5. Invoke stop() and verify the expected interactions.
        // -----------------------------------------------------------------
        runner.stop();

        // Verify that the listener was closed.
        verify(mockListener, times(1)).close();

        // Verify that the client was closed.
        verify(mockClient, times(1)).close();
    }
}
