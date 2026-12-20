package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.util.concurrent.RejectedExecutionException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_stop_Test {

    @Mock
    ServerListener<Client> // mocked listener used by the runner
    mockListener;

    // executes runnables immediately
    private Executor directExecutor = Runnable::run;

    /**
     * Simple concrete runner that keeps a list of clients and implements the abstract methods.
     */
    private static class TestRunner extends ConcurrentServerRunner<Client> {

        private final List<Client> clients = new ArrayList<>();

        TestRunner(ServerListener<Client> listener, Executor executor) {
            super(listener, executor);
        }

        /**
         * Adds a client that will be visited by {@link #accept(ClientVisitor)}.
         */
        void addClient(Client client) {
            clients.add(client);
        }

        @Override
        public void accept(ClientVisitor<Client> visitor) {
            for (Client c : clients) {
                visitor.visit(c);
            }
        }

        @Override
        protected boolean configureClient(Client client) {
            // For the purpose of this test the configuration always succeeds.
            return true;
        }

        @Override
        protected void setRunning(boolean running) {
            // No special instrumentation needed for the stop() test.
            super.setRunning(running);
        }
    }

    @Test
    void stopClosesListenerAndAllClients() throws Exception {
        // Arrange: create two mock clients and a runner that knows about them.
        Client client1 = mock(Client.class);
        Client client2 = mock(Client.class);
        TestRunner runner = new TestRunner(mockListener, directExecutor);
        runner.addClient(client1);
        runner.addClient(client2);
        // Act: invoke the method under test.
        runner.stop();
        // Assert: the listener and each client must be closed exactly once.
        verify(mockListener, times(1)).close();
        verify(client1, times(1)).close();
        verify(client2, times(1)).close();
    }

    /* --------------------------------------------------------------
     *  Listener throws checked IOException – exception must propagate.
     * -------------------------------------------------------------- */
    @Test
    void stopPropagatesIOExceptionWhenListenerCloseFails() throws Exception {
        // Arrange
        doThrow(new IOException("listener failure")).when(mockListener).close();
        TestRunner runner = new TestRunner(mockListener, directExecutor);
        // No clients are added – accept() would iterate an empty list.
        // Act & Assert
        IOException ex = assertThrows(IOException.class, runner::stop, "stop() should propagate IOException from listener.close()");
        assertEquals("listener failure", ex.getMessage());
        verify(mockListener, times(1)).close();
        // accept() is never reached, therefore no client interactions.
    }

    /* --------------------------------------------------------------
     *  accept() throws a runtime exception – exception must propagate.
     * -------------------------------------------------------------- */
    @Test
    void stopPropagatesRuntimeExceptionFromAccept() throws Exception {
        // Arrange
        // Listener behaves normally.
        TestRunner runner = new TestRunner(mockListener, directExecutor) {

            @Override
            public void accept(ClientVisitor<Client> visitor) {
                throw new RejectedExecutionException("accept failure");
            }
        };
        // Act & Assert
        RejectedExecutionException ex = assertThrows(RejectedExecutionException.class, runner::stop, "stop() should propagate runtime exception thrown by accept()");
        assertEquals("accept failure", ex.getMessage());
        // Listener.close() is invoked before the exception bubbles up.
        verify(mockListener, times(1)).close();
    }

    /* --------------------------------------------------------------
     *  No clients – accept() receives an empty collection.
     * -------------------------------------------------------------- */
    @Test
    void stopWithNoClientsExecutesSuccessfully() throws Exception {
        // Arrange
        TestRunner runner = new TestRunner(mockListener, directExecutor);
        // No clients are added -> empty list.
        // Act
        runner.stop();
        // Assert
        verify(mockListener, times(1)).close();
        // No client.close() calls because there are no clients.
    }

    /* --------------------------------------------------------------
     *  Listener throws unchecked exception – exception must propagate.
     * -------------------------------------------------------------- */
    @Test
    void stopPropagatesUncheckedExceptionFromListener() throws Exception {
        // Arrange
        doThrow(new IllegalStateException("illegal state")).when(mockListener).close();
        TestRunner runner = new TestRunner(mockListener, directExecutor);
        // No clients; accept() would not be reached.
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, runner::stop, "stop() should propagate unchecked exception from listener.close()");
        assertEquals("illegal state", ex.getMessage());
        verify(mockListener, times(1)).close();
    }
}
