package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@link ConcurrentServerRunner#stop()} method.
 */
public class ConcurrentServerRunner_stop_3_SBDTest {

    @Test
    public void testStop() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a real instance of ConcurrentServerRunner and spy it so
        //    we can stub the protected {@code accept} method.
        // -----------------------------------------------------------------
        ConcurrentServerRunner runner = Mockito.spy(new ConcurrentServerRunner());

        // -----------------------------------------------------------------
        // 2. Mock the listener (a ServerSocket) and inject it into the runner.
        // -----------------------------------------------------------------
        ServerSocket mockListener = mock(ServerSocket.class);
        // make close() do nothing (it already does, but we want to verify the call)
        doNothing().when(mockListener).close();

        // The field name in ConcurrentServerRunner is "listener" (as shown in the
        // source comment). Use reflection to set it.
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, mockListener);

        // -----------------------------------------------------------------
        // 3. Prepare a mock client that implements Closeable (the generic type
        //    used by ConcurrentServerRunner). The stop() implementation calls
        //    client.close().
        // -----------------------------------------------------------------
        Closeable mockClient = mock(Closeable.class);
        doNothing().when(mockClient).close();

        // -----------------------------------------------------------------
        // 4. Stub the protected accept(...) method so that it invokes the
        //    visitor on our mock client. The signature of accept is:
        //        void accept(ClientVisitor<T> visitor)
        //    where the visitor has a single method: void visit(T client).
        // -----------------------------------------------------------------
        doAnswer(invocation -> {
            Object visitor = invocation.getArgument(0);
            // The visitor is a generated anonymous class that implements
            // ClientVisitor<T>. Use reflection to call its visit method.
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
