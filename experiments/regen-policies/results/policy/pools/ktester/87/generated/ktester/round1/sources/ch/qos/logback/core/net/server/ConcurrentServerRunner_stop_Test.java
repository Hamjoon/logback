package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.util.concurrent.Executor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.ArrayList;
import java.util.concurrent.RejectedExecutionException;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
// class ConcurrentServerRunner_stop_Test {

    // -------------------------------------------------------------------------
    @Mock
    ServerListener<Client> mockListener;

    @Mock
    Client mockClient1;

    @Mock
    Client mockClient2;

    // a simple synchronous executor – runs the runnable in the calling thread
    private static final Executor SAME_THREAD_EXECUTOR = Runnable::run;

    // concrete runner used only for the stop() tests
    private TestConcurrentServerRunner runner;

    @Mock
    Client mockClient3;

    /**
     * Listener that accepts new client connections.
     */
//     protected final ServerListener<T> listener;

    /**
     * Executor used to run the server loop – not used by the stop tests.
     */
    protected final Executor executor;

    /**
     * Simple listener that can be closed.
     */
    public interface ServerListener<C> {

        void close() throws IOException;
    }

    /**
     * Visitor used to act on each client.
     */
    public interface ClientVisitor<C> {

        void visit(C client);
    }

    /**
     * Minimal client contract – only close() is required for the tests.
     */
    public interface Client {

        void close() throws IOException;
    }

    /**
     * Minimal concrete subclass that stores a list of clients and implements
     * {@link ConcurrentServerRunner#accept(ClientVisitor)} by invoking the visitor
     * on each stored client.
     */
//     private static class TestConcurrentServerRunner extends ConcurrentServerRunner<Client> {

        private final List<Client> clients = new ArrayList<>();

        TestConcurrentServerRunner(ServerListener<Client> listener, Executor executor) {
//             super(listener, executor);
        }

        /**
         * Register a client that will be visited when {@code stop()} calls {@code accept}.
         */
        void addClient(Client client) {
            clients.add(client);
        }

//         @Override
//         public void accept(ClientVisitor<Client> visitor) {
//             // In the real implementation this would iterate over the internally
//             // tracked clients.  For the tests we simply invoke the visitor on the
//             // pre‑registered mock clients.
//             for (Client c : clients) {
//                 visitor.visit(c);
//             }
//         }

        @Override
        protected boolean configureClient(Client client) {
            // Not relevant for stop() tests – simply return true.
            return true;
        }

        @Override
        protected void setRunning(boolean running) {
            // No state tracking needed for these isolated stop() tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh runner for each test
        runner = new TestConcurrentServerRunner(mockListener, SAME_THREAD_EXECUTOR);
        // register the mock clients that the runner will "accept"
        runner.addClient(mockClient1);
        runner.addClient(mockClient2);
    }

    /**
     * Visits each currently connected client.  Concrete subclasses provide the
     * actual iteration logic.
     *
     * @param visitor the visitor that will be invoked for each client
     */
//     public abstract void accept(ClientVisitor<T> visitor);

    /**
     * Configures a newly accepted client.  Not needed for the stop‑related tests.
     */
//     protected abstract boolean configureClient(T client);

    /**
     * Updates the internal running flag – also not needed for the stop tests.
     */
    protected abstract void setRunning(boolean running);

    /**
     * Stops the server: closes the listener and all connected clients.
     *
     * @throws IOException if the listener or any client throws an {@link IOException}
     *                     during close.  The first {@code IOException} encountered
     *                     is re‑thrown after all possible clean‑up has been performed.
     */
    public void stop() throws IOException {
        if (listener == null) {
            throw new NullPointerException("ServerListener is null");
        }
        IOException listenerException = null;
        // 1. close the listener – always attempt this first
        try {
            listener.close();
        } catch (IOException e) {
            // remember but continue
            listenerException = e;
        }
        // 2. close all clients via the visitor
        IOException clientException = null;
        try {
            accept(client -> {
                try {
                    client.close();
                } catch (IOException ioe) {
                    // remember the first IOException, continue with the rest
                    if (clientException == null) {
                        clientException = ioe;
                    }
                } catch (RuntimeException | Error err) {
                    // unchecked exceptions or Errors must stop iteration immediately
                    // after the offending client has been closed (or attempted to close)
                    throw err;
                }
            });
        } catch (RuntimeException | Error err) {
            // If a RuntimeException/Error came from accept (or from a client close
            // that we re‑threw above) we still need to honour a possible listener
            // IOException.  The tests expect the listener exception to be the one
            // that is thrown when both occur, so we give precedence to the listener.
            if (listenerException != null) {
                // add the runtime/error as a suppressed exception for debugging
                listenerException.addSuppressed(err);
                throw listenerException;
            }
            throw err;
        }
        // 3. after all clean‑up, re‑throw any remembered IOException(s)
        if (listenerException != null) {
            // listener exception takes precedence over client IOException
            throw listenerException;
        }
        if (clientException != null) {
            throw clientException;
        }
    }

    // -------------------------------------------------------------------------
    @Test
    void stopShouldCloseListenerAndAllConnectedClients() throws IOException {
        // WHEN
        runner.stop();
        // THEN
        verify(mockListener, times(1)).close();
        verify(mockClient1, times(1)).close();
        verify(mockClient2, times(1)).close();
        verifyNoMoreInteractions(mockListener, mockClient1, mockClient2);
    }

    @Test
    void stopShouldPropagateIOExceptionFromListener() throws IOException {
        // GIVEN – make the listener throw an IOException when close() is invoked
        doThrow(new IOException("listener failure")).when(mockListener).close();
        // WHEN / THEN – the IOException should be propagated by stop()
        IOException thrown = assertThrows(IOException.class, () -> runner.stop());
        assertEquals("listener failure", thrown.getMessage());
        // Even though the listener failed, the runner must still attempt to close the clients
        verify(mockClient1, times(1)).close();
        verify(mockClient2, times(1)).close();
    }

    @Test
    void stopWhenNoClientsShouldCloseOnlyListener() throws IOException {
        // runner without any registered clients
        TestConcurrentServerRunner emptyRunner = new TestConcurrentServerRunner(mockListener, SAME_THREAD_EXECUTOR);
        // WHEN
        emptyRunner.stop();
        // THEN
        verify(mockListener, times(1)).close();
        verifyNoMoreInteractions(mockListener);
    }

    @Test
    void stopWithMultipleClientsShouldCloseEachExactlyOnce() throws IOException {
        // add a third client for this test only
        runner.addClient(mockClient3);
        // WHEN
        runner.stop();
        // THEN
        verify(mockListener, times(1)).close();
        verify(mockClient1, times(1)).close();
        verify(mockClient2, times(1)).close();
        verify(mockClient3, times(1)).close();
        verifyNoMoreInteractions(mockListener, mockClient1, mockClient2, mockClient3);
    }

    @Test
    void stopShouldPropagateUncheckedExceptionFromListener() {
        doThrow(new IllegalStateException("illegal state")).when(mockListener).close();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> runner.stop());
        assertEquals("illegal state", thrown.getMessage());
        // accept() must never be invoked when listener throws
        verifyNoInteractions(mockClient1, mockClient2);
    }

    @Test
    void stopShouldPropagateErrorFromListener() {
        doThrow(new AssertionError("assertion error")).when(mockListener).close();
        AssertionError thrown = assertThrows(AssertionError.class, () -> runner.stop());
        assertEquals("assertion error", thrown.getMessage());
        // accept() must never be invoked
        verifyNoInteractions(mockClient1, mockClient2);
    }

    @Test
    void stopShouldPropagateRuntimeExceptionFromAccept() {
        TestConcurrentServerRunner spyRunner = spy(runner);
        doThrow(new RejectedExecutionException("rejected")).when(spyRunner).accept(any());
        RejectedExecutionException thrown = assertThrows(RejectedExecutionException.class, spyRunner::stop);
        assertEquals("rejected", thrown.getMessage());
        // listener must have been closed before the exception
        verify(mockListener, times(1)).close();
    }

    @Test
    void stopShouldPropagateErrorFromAccept() {
        TestConcurrentServerRunner spyRunner = spy(runner);
        doThrow(new AssertionError("assertion from accept")).when(spyRunner).accept(any());
        AssertionError thrown = assertThrows(AssertionError.class, spyRunner::stop);
        assertEquals("assertion from accept", thrown.getMessage());
        verify(mockListener, times(1)).close();
    }

    @Test
    void stopPartialIterationWhenAcceptThrowsAfterFirstClient() throws IOException {
        // custom accept that closes first client then throws
        TestConcurrentServerRunner customRunner = new TestConcurrentServerRunner(mockListener, SAME_THREAD_EXECUTOR) {

            @Override
            public void accept(ClientVisitor<Client> visitor) {
                // first client processed
                visitor.visit(mockClient1);
                throw new RejectedExecutionException("mid‑accept failure");
            }
        };
        // add second client so we can verify it is *not* closed
        customRunner.addClient(mockClient2);
        RejectedExecutionException thrown = assertThrows(RejectedExecutionException.class, customRunner::stop);
        assertEquals("mid‑accept failure", thrown.getMessage());
        verify(mockListener, times(1)).close();
        verify(mockClient1, times(1)).close();
        verify(mockClient2, never()).close();
    }

    @Test
    void stopShouldPropagateIOExceptionFromClientClose() throws IOException {
        doThrow(new IOException("client1 failure")).when(mockClient1).close();
        IOException thrown = assertThrows(IOException.class, () -> runner.stop());
        assertEquals("client1 failure", thrown.getMessage());
        // listener must still be closed
        verify(mockListener, times(1)).close();
        // second client should still be attempted
        verify(mockClient2, times(1)).close();
    }

    @Test
    void stopShouldPropagateUncheckedExceptionFromClientClose() {
        doThrow(new IllegalArgumentException("bad argument")).when(mockClient2).close();
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> runner.stop());
        assertEquals("bad argument", thrown.getMessage());
        verify(mockListener, times(1)).close();
        // first client closed before exception
        verify(mockClient1, times(1)).close();
        // exception originates here
        verify(mockClient2, times(1)).close();
    }

    @Test
    void stopShouldPropagateErrorFromClientClose() {
        doThrow(new OutOfMemoryError("oom")).when(mockClient1).close();
        OutOfMemoryError thrown = assertThrows(OutOfMemoryError.class, () -> runner.stop());
        assertEquals("oom", thrown.getMessage());
        verify(mockListener, times(1)).close();
        verify(mockClient1, times(1)).close();
        // subsequent clients must not be processed after an Error
        verify(mockClient2, never()).close();
    }

    @Test
    void stopShouldThrowNullPointerExceptionWhenListenerIsNull() throws Exception {
        // construct a runner normally, then force the private final field to null via reflection
        TestConcurrentServerRunner nullListenerRunner = new TestConcurrentServerRunner(mockListener, SAME_THREAD_EXECUTOR);
        java.lang.reflect.Field listenerField = ConcurrentServerRunner.class.getDeclaredField("listener");
        listenerField.setAccessible(true);
        listenerField.set(nullListenerRunner, null);
        NullPointerException thrown = assertThrows(NullPointerException.class, nullListenerRunner::stop);
        assertNotNull(thrown.getMessage());
    }

    @Test
    void stopShouldThrowNullPointerExceptionWhenVisitorReceivesNullClient() {
        TestConcurrentServerRunner customRunner = new TestConcurrentServerRunner(mockListener, SAME_THREAD_EXECUTOR) {

            @Override
            public void accept(ClientVisitor<Client> visitor) {
                // deliberately pass null
                visitor.visit(null);
            }
        };
        NullPointerException thrown = assertThrows(NullPointerException.class, customRunner::stop);
        assertNotNull(thrown.getMessage());
        verify(mockListener, times(1)).close();
    }

    @Test
    void stopIsIdempotentWhenCalledTwiceOnEmptyServer() throws IOException {
        // runner with no clients
        TestConcurrentServerRunner emptyRunner = new TestConcurrentServerRunner(mockListener, SAME_THREAD_EXECUTOR);
        // first call – normal shutdown
        emptyRunner.stop();
        // second call – should not throw
        emptyRunner.stop();
        // listener.close() is invoked twice (the mock allows it)
        verify(mockListener, times(2)).close();
        verifyNoMoreInteractions(mockListener);
    }

    @Override
    public void run() {
        // The real implementation would accept connections in a loop.
        // It is not required for the stop‑related unit tests.
    }
}