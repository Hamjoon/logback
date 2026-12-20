package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.ConcurrentServerRunner;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_run_5_SBDTest {

    @Test
    public void testRun() throws Exception {
        // ----- mocks ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        ConcurrentServerRunner.Listener<Object> listenerMock = mock(ConcurrentServerRunner.Listener.class);
        @SuppressWarnings("unchecked")
        Object clientMock = mock(Object.class);
        Executor executorMock = mock(Executor.class);

        // accept one client, then throw InterruptedException to break the loop
        when(listenerMock.acceptClient())
                .thenReturn(clientMock)               // first iteration – a client
                .thenThrow(new InterruptedException()); // second iteration – stop

        // executor just runs the runnable immediately (no RejectedExecutionException)
        doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run();
            return null;
        }).when(executorMock).execute(any(Runnable.class));

        // ----- runner ---------------------------------------------------------
        ConcurrentServerRunner runner = Mockito.spy(new ConcurrentServerRunner());

        // inject the mocked listener and executor via reflection (they are private in the real class)
        Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(runner, listenerMock);

        Field executorField = ConcurrentServerRunner.class.getDeclaredField("executor");
        executorField.setAccessible(true);
        executorField.set(runner, executorMock);

        // make configureClient always succeed
        doReturn(true).when(runner).configureClient(any());

        // suppress noisy logging (addInfo / addError) – they are protected in the real class
        doNothing().when(runner).addInfo(anyString());
        doNothing().when(runner).addError(anyString());

        // ----- execution ------------------------------------------------------
        Thread t = new Thread(runner::run, "ConcurrentServerRunner-test-thread");
        t.start();

        // give the thread a moment to process the first client
        Thread.sleep(200);

        // interrupt to cause the loop to exit (the second acceptClient will throw)
        t.interrupt();
        t.join(1000); // wait for termination

        // ----- verifications ---------------------------------------------------
        // running flag should be set true then false
        verify(runner).setRunning(true);
        verify(runner).setRunning(false);

        // listener should have been asked for a client and then closed
        verify(listenerMock, times(2)).acceptClient(); // one success, one InterruptedException
        verify(listenerMock).close();

        // client should have been handed to the executor and NOT closed (successful path)
        verify(executorMock).execute(any(Runnable.class));
        verify(clientMock, never()).close();

        // no error should have been logged
        verify(runner, never()).addError(anyString());
    }
}
