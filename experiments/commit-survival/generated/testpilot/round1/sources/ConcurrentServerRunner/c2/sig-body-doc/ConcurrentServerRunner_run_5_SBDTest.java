package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link ConcurrentServerRunner#run()}.
 *
 * The test creates a {@link ConcurrentServerRunner} instance whose
 * {@code listener} and {@code executor} fields are replaced by Mockito mocks.
 * The mocked listener returns a single mock client and then throws an
 * {@link InterruptedException} to break the run‑loop.  The client is accepted,
 * {@code configureClient} is stubbed to return {@code true}, and the client is
 * handed to the executor which simply runs the supplied {@link Runnable}
 * immediately.  After the loop terminates the test verifies that the runner
 * correctly toggles its running flag, logs the expected messages and closes
 * the listener.
 */
public class ConcurrentServerRunner_run_5_SBDTest {

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a spy of the class under test so we can stub configureClient
        //    and verify protected methods (addInfo, addError, setRunning).
        // -----------------------------------------------------------------
        ConcurrentServerRunner runner = Mockito.spy(new ConcurrentServerRunner());

        // -----------------------------------------------------------------
        // 2. Mock the listener and the client it returns.
        // -----------------------------------------------------------------
        // The concrete type of the listener is not public, therefore we use a
        // generic Object mock and set it via reflection.
        Object mockListener = mock(Object.class);
        Object mockClient = mock(Object.class);

        // listener.acceptClient() should first return the client and then throw
        // InterruptedException to stop the loop.
        when(mockListener.acceptClient())
                .thenReturn(mockClient)          // first iteration
                .thenThrow(new InterruptedException()); // break loop

        // listener.close() must be called at the end.
        doNothing().when(mockListener).close();

        // client.close() must be called if the executor rejects the task.
        doNothing().when(mockClient).close();

        // -----------------------------------------------------------------
        // 3. Mock the executor – it simply runs the Runnable immediately.
        // -----------------------------------------------------------------
        ExecutorService mockExecutor = mock(ExecutorService.class);
        doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run(); // execute synchronously
            return null;
        }).when(mockExecutor).execute(any(Runnable.class));

        // -----------------------------------------------------------------
        // 4. Inject the mocks into the runner via reflection.
        // -----------------------------------------------------------------
        setField(runner, "listener", mockListener);
        setField(runner, "executor", mockExecutor);

        // -----------------------------------------------------------------
        // 5. Stub configureClient to always succeed.
        // -----------------------------------------------------------------
        doReturn(true).when(runner).configureClient(any());

        // -----------------------------------------------------------------
        // 6. Run the method in the current thread (it will exit quickly because
        //    the second call to acceptClient throws InterruptedException).
        // -----------------------------------------------------------------
        runner.run();

        // -----------------------------------------------------------------
        // 7. Verify the sequence of interactions.
        // -----------------------------------------------------------------
        InOrder inOrder = inOrder(runner, mockListener, mockClient, mockExecutor);

        // a) setRunning(true) at the beginning
        inOrder.verify(runner).setRunning(true);

        // b) addInfo about listening (the exact message contains the listener's toString)
        inOrder.verify(runner).addInfo(startsWith("listening on "));

        // c) listener.acceptClient() called at least once
        verify(mockListener, times(2)).acceptClient();

        // d) configureClient called with the client
        verify(runner).configureClient(mockClient);

        // e) executor.execute called with a wrapper runnable
        verify(mockExecutor).execute(any(Runnable.class));

        // f) after the loop finishes setRunning(false) and shutdown log
        inOrder.verify(runner).setRunning(false);
        inOrder.verify(runner).addInfo("shutting down");

        // g) listener.close() must be invoked
        verify(mockListener).close();

        // h) No error should have been logged
        verify(runner, never()).addError(anyString());
    }

    /**
     * Helper that sets a (possibly private) field on the given target object.
     */
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = null;
        Class<?> c = target.getClass();
        // Walk the class hierarchy to find the field
        while (c != null) {
            try {
                f = c.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            }
        }
        assertNotNull("Field '" + name + "' not found", f);
        f.setAccessible(true);
        f.set(target, value);
    }
}
