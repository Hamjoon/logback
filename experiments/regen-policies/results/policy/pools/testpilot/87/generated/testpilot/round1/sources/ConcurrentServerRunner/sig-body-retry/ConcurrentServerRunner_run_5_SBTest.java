package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_run_5_SBTest {

    /**
     * Dummy implementation of {@link Client} used only to satisfy the generic
     * type bound of {@link ServerSocketListener} and {@link ConcurrentServerRunner}.
     */
    private static class DummyClient implements Client {
        // No behaviour required for the test
    }

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // arrange
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServerSocketListener<DummyClient> listener = Mockito.mock(ServerSocketListener.class);
        DummyClient client = Mockito.mock(DummyClient.class);

        // first call returns a client, second call throws to break the loop
        Mockito.when(listener.acceptClient())
                .thenReturn(client)
                .thenThrow(new InterruptedException());

        // we only need to verify that execute() is invoked
        ExecutorService executor = Mockito.mock(ExecutorService.class);

        // create a concrete runner that always accepts the client
        ConcurrentServerRunner<DummyClient> runner = new ConcurrentServerRunner<DummyClient>(listener, executor) {
            @Override
            protected boolean configureClient(DummyClient client) {
                // accept every client
                return true;
            }
        };

        // -----------------------------------------------------------------
        // act
        // -----------------------------------------------------------------
        Thread t = new Thread(runner::run);
        t.start();
        // give the thread a little time to finish (it should stop after the
        // InterruptedException is thrown)
        t.join(2000);

        // -----------------------------------------------------------------
        // assert
        // -----------------------------------------------------------------
        // the client should have been handed to the executor exactly once
        Mockito.verify(executor, Mockito.times(1)).execute(Mockito.any(Runnable.class));

        // the listener must be closed when the server shuts down
        Mockito.verify(listener, Mockito.times(1)).close();

        // the internal running flag must be cleared
        Boolean running = (Boolean) getField(runner, "running");
        assertFalse("Runner should not be running after shutdown", running);
    }

    // -----------------------------------------------------------------
    // Helper methods to set / get private fields via reflection
    // -----------------------------------------------------------------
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
