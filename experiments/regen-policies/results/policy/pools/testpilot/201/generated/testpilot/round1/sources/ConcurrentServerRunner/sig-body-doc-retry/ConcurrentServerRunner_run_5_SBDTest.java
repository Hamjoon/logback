package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Executor;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_run_5_SBDTest {

    /**
     * A minimal concrete implementation of {@link ConcurrentServerRunner}
     * that makes the abstract methods behave in a predictable way for the test.
     */
    static class TestRunner extends ConcurrentServerRunner {
        @Override
        protected boolean configureClient(Object client) {
            // always succeed
            return true;
        }

        @Override
        protected void closeClient(Object client) {
            // no‑op – we do not want any side‑effects in the test
        }
    }

    @Test
    public void testRun() throws Exception {
        // -----------------------------------------------------------------
        // Mocks
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServerRunner.Listener<Object> listenerMock = mock(ServerRunner.Listener.class);
        Object clientMock = mock(Object.class);
        Executor executorMock = mock(Executor.class);

        // First call returns a client, second call throws InterruptedException
        when(listenerMock.acceptClient())
                .thenReturn(clientMock)
                .thenThrow(new InterruptedException());

        // The executor simply runs the supplied Runnable immediately
        doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run();
            return null;
        }).when(executorMock).execute(any(Runnable.class));

        // -----------------------------------------------------------------
        // Runner (spied so we can verify protected calls)
        // -----------------------------------------------------------------
        TestRunner runner = Mockito.spy(new TestRunner());

        // Inject the mocked listener and executor via reflection
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, listenerMock);

        Field executorField = ConcurrentServerRunner.class.getDeclaredField("executor");
        executorField.setAccessible(true);
        executorField.set(runner, executorMock);

        // Suppress noisy logging (addInfo / addError are protected in the real class)
        doNothing().when(runner).addInfo(anyString());
        doNothing().when(runner).addError(anyString());

        // -----------------------------------------------------------------
        // Execution
        // -----------------------------------------------------------------
        Thread t = new Thread(runner::run, "ConcurrentServerRunner-test-thread");
        t.start();

        // Give the thread a moment to process the first client
        Thread.sleep(200);

        // Interrupt the thread – the next acceptClient will throw and the loop will exit
        t.interrupt();
        t.join(1000); // wait for termination (max 1 s)

        // -----------------------------------------------------------------
        // Verifications
        // -----------------------------------------------------------------
        // The runner should have set the running flag to true and then to false
        verify(runner).setRunning(true);
        verify(runner).setRunning(false);

        // Listener should have been asked for a client twice (once success, once exception) and then closed
        verify(listenerMock, times(2)).acceptClient();
        verify(listenerMock).close();

        // The client should have been handed to the executor
        verify(executorMock).execute(any(Runnable.class));

        // No error should have been logged
        verify(runner, never()).addError(anyString());
    }
}
