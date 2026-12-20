package ch.qos.logback.core.net.server;

import org.junit.Test;
import org.mockito.InOrder;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.RejectedExecutionException;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code run()} method of {@link ConcurrentServerRunner}.
 * <p>
 * The test creates a concrete subclass that injects mocked
 * {@code ServerListener} and {@code ExecutorService} instances. The listener
 * returns a single mock client and then throws {@link InterruptedException}
 * to terminate the loop. The client is accepted, configured and handed
 * to the executor. After {@code run()} returns we verify that:
 * <ul>
 *   <li>the runner was marked as running during execution and cleared afterwards,</li>
 *   <li>the client was not closed (normal path),</li>
 *   <li>the executor received exactly one {@code execute} call,</li>
 *   <li>the listener was closed, and the calls happened in the expected order.</li>
 * </ul>
 */
public class ConcurrentServerRunner_run_5_SBDTest {

    /**
     * Concrete runner used for the test. It exposes the {@code running}
     * flag via {@code isRunning()} and forces {@code configureClient} to
     * succeed.
     */
    private static class TestRunner extends ConcurrentServerRunner<Client> {

        TestRunner(ServerListener<Client> listener, ExecutorService executor) {
            super(listener, executor);
        }

        // make the runner think it is always configured correctly
        @Override
        protected boolean configureClient(Client client) {
            return true;
        }

        // suppress logging – we only need to know that the methods are called
        @Override
        public void addInfo(String msg) {
            // no‑op
        }

        @Override
        public void addError(String msg) {
            // no‑op
        }

        // expose the running flag for assertions (must stay public)
        @Override
        public boolean isRunning() {
            return super.isRunning();
        }
    }

    @Test
    public void testRun() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock client
        Client mockClient = mock(Client.class);

        // mock listener: first call returns a client, second call throws
        // InterruptedException to break the loop.
        @SuppressWarnings("unchecked")
        ServerListener<Client> mockListener = mock(ServerListener.class);
        when(mockListener.accept())
                .thenReturn(mockClient)                     // first iteration
                .thenThrow(new InterruptedException());    // terminate loop

        // mock executor – we just want to verify that execute() is called.
        ExecutorService mockExecutor = mock(ExecutorService.class);
        // make execute() run the supplied Runnable so that any internal
        // behaviour (e.g. client wrapper) is exercised.
        doAnswer(invocation -> {
            Runnable r = invocation.getArgument(0);
            r.run();
            return null;
        }).when(mockExecutor).execute(any(Runnable.class));

        // create the runner under test
        TestRunner runner = new TestRunner(mockListener, mockExecutor);

        // ----- act -----------------------------------------------------------
        runner.run();

        // ----- assert ---------------------------------------------------------
        // 1. runner should have cleared the running flag
        assertFalse("Runner must not be running after run() returns", runner.isRunning());

        // 2. client should not have been closed (normal path)
        verify(mockClient, never()).close();

        // 3. executor must have been asked to execute exactly one task
        verify(mockExecutor, times(1)).execute(any(Runnable.class));

        // 4. listener must have been closed at the end of run()
        verify(mockListener, times(1)).close();

        // 5. verify ordering: accept -> execute -> listener.close
        InOrder inOrder = inOrder(mockListener, mockExecutor);
        inOrder.verify(mockListener).accept();               // first accept
        inOrder.verify(mockExecutor).execute(any(Runnable.class));
        inOrder.verify(mockListener).close();                // shutdown
    }
}
