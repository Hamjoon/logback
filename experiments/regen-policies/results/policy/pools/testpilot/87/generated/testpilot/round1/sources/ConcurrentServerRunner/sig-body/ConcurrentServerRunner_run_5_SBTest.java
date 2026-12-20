package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_run_5_SBTest {

    @Test
    public void testRun() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock listener that will return a client once and then throw
        // InterruptedException to break the loop
        @SuppressWarnings("unchecked")
        ServerSocketListener<Object> listener = Mockito.mock(ServerSocketListener.class);
        Object client = Mockito.mock(Object.class);
        Mockito.when(listener.acceptClient())
                .thenReturn(client)                     // first iteration
                .thenThrow(new InterruptedException()); // second iteration -> exit loop

        // mock executor – we only need to verify that execute() is called
        ExecutorService executor = Mockito.mock(ExecutorService.class);

        // create a concrete runner that always accepts the client
        ConcurrentServerRunner<Object> runner = new ConcurrentServerRunner<Object>() {
            @Override
            protected boolean configureClient(Object client) {
                // accept every client
                return true;
            }
        };

        // inject the mocks into the runner (fields are private in the original class)
        setField(runner, "listener", listener);
        setField(runner, "executor", executor);

        // ----- act -----------------------------------------------------------
        Thread t = new Thread(runner::run);
        t.start();
        // give the thread a little time to finish (it should stop after the
        // InterruptedException is thrown)
        t.join(2000);

        // ----- assert --------------------------------------------------------
        // the client should have been handed to the executor exactly once
        Mockito.verify(executor, Mockito.times(1)).execute(Mockito.any(Runnable.class));

        // the listener must be closed when the server shuts down
        Mockito.verify(listener, Mockito.times(1)).close();

        // the internal running flag must be cleared
        Boolean running = (Boolean) getField(runner, "running");
        assertFalse("Runner should not be running after shutdown", running);
    }

    // -----------------------------------------------------------------------
    // Helper methods to set / get private fields via reflection
    // -----------------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = findField(target.getClass(), name);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> cur = clazz;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }
}
