package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ServerSocketListener_close_2_SDTest {

    @Test
    public void testClose() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a ServerSocketListener instance.
        //    The class is abstract, therefore we create a mock that calls
        //    real methods (CALLS_REAL_METHODS) so that the actual close()
        //    implementation is exercised without needing a concrete subclass.
        // -----------------------------------------------------------------
        ServerSocketListener listener = Mockito.mock(ServerSocketListener.class,
                                                     Mockito.CALLS_REAL_METHODS);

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
