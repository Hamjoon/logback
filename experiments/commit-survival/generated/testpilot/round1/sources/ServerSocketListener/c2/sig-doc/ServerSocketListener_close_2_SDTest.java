package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ServerSocketListener_close_2_SDTest {

    @Test
    public void testClose() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a ServerSocketListener instance (use the most permissive ctor)
        // -----------------------------------------------------------------
        ServerSocketListener listener;
        try {
            Constructor<ServerSocketListener> ctor = ServerSocketListener.class
                    .getDeclaredConstructor(int.class);
            ctor.setAccessible(true);
            listener = ctor.newInstance(0); // bind to any free port
        } catch (NoSuchMethodException e) {
            Constructor<ServerSocketListener> ctor = ServerSocketListener.class
                    .getDeclaredConstructor();
            ctor.setAccessible(true);
            listener = ctor.newInstance();
        }

        // -----------------------------------------------------------------
        // 2. Replace the internal ServerSocket with a Mockito mock
        // -----------------------------------------------------------------
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        Field socketField = ServerSocketListener.class.getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        socketField.set(listener, mockSocket);

        // -----------------------------------------------------------------
        // 3. If the listener maintains a running flag, set it to true so that
        //    close() has something to turn off.
        // -----------------------------------------------------------------
        try {
            Field runningField = ServerSocketListener.class.getDeclaredField("running");
            runningField.setAccessible(true);
            runningField.setBoolean(listener, true);
        } catch (NoSuchFieldException ignored) {
            // The class may not expose a running flag – that's fine.
        }

        // -----------------------------------------------------------------
        // 4. Invoke close() and verify behaviour
        // -----------------------------------------------------------------
        listener.close();

        // Verify that the underlying ServerSocket was asked to close.
        Mockito.verify(mockSocket, Mockito.times(1)).close();

        // Verify that the listener is no longer marked as running (if such a flag exists)
        try {
            Field runningField = ServerSocketListener.class.getDeclaredField("running");
            runningField.setAccessible(true);
            boolean running = runningField.getBoolean(listener);
            assertThat("Listener should not be running after close()", running, is(false));
        } catch (NoSuchFieldException ignored) {
            // No running flag – nothing further to assert.
        }

        // Verify that the ServerSocket reference has been cleared (common pattern)
        Object socketAfterClose = socketField.get(listener);
        assertThat("ServerSocket reference should be cleared after close()", socketAfterClose, nullValue());
    }
}
