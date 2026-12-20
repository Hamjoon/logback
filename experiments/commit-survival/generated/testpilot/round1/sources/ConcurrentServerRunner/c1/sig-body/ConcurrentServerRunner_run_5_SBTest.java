package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ServerSocketListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

public class ConcurrentServerRunner_run_5_SBTest {

    @Test
    public void testRun() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock a listener that will return one client and then throw InterruptedException
        @SuppressWarnings("unchecked")
        ServerSocketListener<Object> listener = (ServerSocketListener<Object>) Mockito.mock(ServerSocketListener.class);
        Object client = Mockito.mock(Object.class);
        Mockito.when(listener.acceptClient())
                .thenReturn(client)                 // first call – normal client
                .thenThrow(new InterruptedException()); // second call – break the loop

        // mock an executor that runs the submitted Runnable immediately
        ExecutorService executor = Mockito.mock(ExecutorService.class);
        Mockito.doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run();               // execute synchronously
            return null;
        }).when(executor).execute(Mockito.any(Runnable.class));

        // concrete runner that uses the mocked listener / executor
        class TestRunner extends ConcurrentServerRunner<Object> {
            TestRunner(ServerSocketListener<Object> l, ExecutorService e) {
                this.listener = l;
                this.executor = e;
            }

            @Override
            protected boolean configureClient(Object client) {
                // accept the client – no special configuration needed for the test
                return true;
            }
        }

        TestRunner runner = new TestRunner(listener, executor);

        // ----- act -----------------------------------------------------------
        Thread t = new Thread(runner::run);
        t.start();
        t.join(2000); // wait for the runner to finish (it should stop after the interrupt)

        // ----- assert --------------------------------------------------------
        // the runner must have stopped
        Field runningField = ConcurrentServerRunner.class.getDeclaredField("running");
        runningField.setAccessible(true);
        boolean running = (boolean) runningField.get(runner);
        assertFalse("Runner should not be running after termination", running);

        // listener must have been closed exactly once
        Mockito.verify(listener, Mockito.times(1)).close();

        // executor must have been asked to execute exactly one task (the client wrapper)
        Mockito.verify(executor, Mockito.times(1)).execute(Mockito.any(Runnable.class));

        // the client should NOT have been closed because configureClient returned true
        Mockito.verifyNoMoreInteractions(client);
    }
}
