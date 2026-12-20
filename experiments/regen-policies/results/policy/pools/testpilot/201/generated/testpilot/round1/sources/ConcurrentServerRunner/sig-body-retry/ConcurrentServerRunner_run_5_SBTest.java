package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.concurrent.ExecutorService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class ConcurrentServerRunner_run_5_SBTest {

    @Test
    public void testRun() throws Exception {
        // ----- mocks ---------------------------------------------------------
        @SuppressWarnings("unchecked")
        ServerSocketListener<Client> listener = mock(ServerSocketListener.class);
        ExecutorService executor = mock(ExecutorService.class);
        Client client = mock(Client.class);

        // first call returns a client, second call throws InterruptedException to stop the loop
        when(listener.acceptClient())
                .thenReturn(client)
                .thenThrow(new InterruptedException());

        // executor just accepts the runnable
        doNothing().when(executor).execute(any(Runnable.class));

        // ----- runner (real implementation) ----------------------------------
        ConcurrentServerRunner<Client> realRunner = new ConcurrentServerRunner<Client>(listener, executor) {
            @Override
            protected boolean configureClient(Client client) {
                // accept every client
                return true;
            }
        };
        // spy to verify protected calls (setRunning, addInfo, addError)
        ConcurrentServerRunner<Client> runner = Mockito.spy(realRunner);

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
