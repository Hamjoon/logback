package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import ch.qos.logback.core.net.server.ServerSocketListener;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.Closeable;
import java.util.concurrent.ExecutorService;

import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_run_5_SBTest {

    @Test
    public void testRun() throws Exception {
        // ----- mocks ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServerSocketListener<Closeable> listener = mock(ServerSocketListener.class);
        ExecutorService executor = mock(ExecutorService.class);
        Closeable client = mock(Closeable.class);

        // first call returns a client, second call throws InterruptedException to stop the loop
        when(listener.acceptClient())
                .thenReturn(client)
                .thenThrow(new InterruptedException());

        // executor just accepts the runnable
        doNothing().when(executor).execute(any(Runnable.class));

        // ----- runner (real implementation) ----------------------------------
        ConcurrentServerRunner<Closeable> realRunner = new ConcurrentServerRunner<Closeable>() {
            @Override
            protected boolean configureClient(Closeable client) {
                // accept every client
                return true;
            }
        };
        // spy to verify protected calls (setRunning, addInfo, addError)
        ConcurrentServerRunner<Closeable> runner = Mockito.spy(realRunner);

        // ----- inject mocks via reflection ------------------------------------
        java.lang.reflect.Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, listener);

        java.lang.reflect.Field executorField = ConcurrentServerRunner.class.getDeclaredField("executor");
        executorField.setAccessible(true);
        executorField.set(runner, executor);

        // ----- execute --------------------------------------------------------
        runner.run();

        // ----- verifications --------------------------------------------------
        // ensure the runner reported its state correctly
        verify(runner).setRunning(true);
        verify(runner).setRunning(false);

        // client was accepted and handed to the executor
        verify(executor).execute(any(Runnable.class));

        // listener was closed after the loop terminated
        verify(listener).close();

        // because configureClient returned true and execution succeeded,
        // the client must NOT have been closed by the runner
        verify(client, never()).close();

        // no error should have been logged
        verify(runner, never()).addError(anyString());
    }
}
