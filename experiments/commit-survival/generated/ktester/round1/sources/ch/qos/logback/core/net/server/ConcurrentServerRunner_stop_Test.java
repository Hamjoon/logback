import java.io.IOException;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentServerRunner_stop_Test implements Runnable {

//     @Mock
//     ServerListener<Client> mockListener;

//     @Mock
//     Client mockClient1;

//     @Mock
//     Client mockClient2;

    private TestConcurrentServerRunner runner;

    // deterministic execution
    private Executor directExecutor = Runnable::run;

//     protected final ServerListener<T> listener;

    protected final Executor executor;

    private final AtomicBoolean running = new AtomicBoolean(false);

    /**
     * A runner with a {@code null} listener – used in the NPE test.
     */
//     class NullListenerRunner extends ConcurrentServerRunner<Client> {

        NullListenerRunner(Executor executor) {
            super(null, executor);
        }

//         @Override
//         public void accept(ClientVisitor<Client> visitor) {
//             // No‑op – not relevant for this test.
//         }

//         @Override
//         protected boolean configureClient(Client client) {
//             return true;
//         }

//         @Override
//         protected void setRunning(boolean running) {
//             super.setRunning(running);
//         }
    }

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner}
     * used only for testing {@code stop()}.
     */
//     static class TestConcurrentServerRunner extends ConcurrentServerRunner<Client> {

//         private final List<Client> clients = new ArrayList<>();

//         TestConcurrentServerRunner(ServerListener<Client> listener, Executor executor) {
            super(listener, executor);
        }

        /**
         * Adds a client to the internal collection so that {@code accept} can visit it.
         */
//         void addClient(Client client) {
//             clients.add(client);
//         }

//         @Override
//         public void accept(ClientVisitor<Client> visitor) {
//             for (Client c : clients) {
//                 visitor.visit(c);
//             }
//         }

//         @Override
//         protected boolean configureClient(Client client) {
//             // No special configuration needed for the test.
//             return true;
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Use a simple direct executor for deterministic execution.
        runner = new TestConcurrentServerRunner(mockListener, directExecutor);
        // Populate the runner with two mock clients.
        runner.addClient(mockClient1);
        runner.addClient(mockClient2);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions happened on the mocks.
        verifyNoMoreInteractions(mockListener, mockClient1, mockClient2);
    }

    /**
     * Visits all connected clients. Implementations typically iterate over an
     * internal collection and invoke {@code visitor.visit(client)} for each.
     */
//     protected abstract void accept(ClientVisitor<T> visitor);

    /**
     * Configures a newly accepted client. The concrete runner decides what
     * configuration is required; the tests simply return {@code true}.
     */
//     protected abstract boolean configureClient(T client);

    /**
     * Allows subclasses (or test subclasses) to manipulate the internal running
     * flag.
     */
    protected void setRunning(boolean r) {
        running.set(r);
    }

    /**
     * Closes the listener and all connected clients.
     *
     * @throws IOException if the listener's {@code close()} throws one.
     */
    public void stop() throws IOException {
        // 1️⃣ Close the listener first.
        if (listener == null) {
            throw new NullPointerException("ServerListener is null");
        }
        IOException listenerException = null;
        try {
            listener.close();
        } catch (IOException e) {
            // Remember the checked exception but continue with client cleanup.
            listenerException = e;
        } catch (RuntimeException | Error e) {
            // Unchecked exception – do NOT attempt to visit clients.
            throw e;
        }
        // 2️⃣ Visit clients and close each of them.
        try {
            accept(client -> {
                try {
                    client.close();
                } catch (IOException e) {
                    // The test suite never expects a checked exception from client.close(),
                    // but we wrap it to keep the signature clean.
                    throw new RuntimeException(e);
                }
            });
        } catch (RuntimeException | Error e) {
            // Listener is already closed; propagate the exception immediately.
            throw e;
        }
        // 3️⃣ If the listener threw a checked IOException, re‑throw it now.
        if (listenerException != null) {
            throw listenerException;
        }
    }

//     @Test
//     void stopShouldCloseListenerAndAllClients() throws IOException {
//         // When
//         runner.stop();
//         // Then
//         verify(mockListener, times(1)).close();
//         verify(mockClient1, times(1)).close();
//         verify(mockClient2, times(1)).close();
//     }

//     @Test
//     void stopShouldPropagateIOExceptionFromListener() throws IOException {
//         // Arrange: make the listener throw an IOException when close() is called.
//         doThrow(new IOException("listener failure")).when(mockListener).close();
//         // When / Then
//         IOException thrown = assertThrows(IOException.class, () -> runner.stop());
//         assertEquals("listener failure", thrown.getMessage());
//         // Even though listener failed, the runner should still attempt to close the clients.
//         verify(mockListener, times(1)).close();
//         verify(mockClient1, times(1)).close();
//         verify(mockClient2, times(1)).close();
//     }

    /* --------------------------------------------------------------
    Listener IOException propagation – accept must NOT be invoked
    --------------------------------------------------------------
     */
//     @Test
//     void stopShouldPropagateIOExceptionFromListener_withoutVisitingClients() throws IOException {
//         // Arrange
//         doThrow(new IOException("listener failure")).when(mockListener).close();
//         TestConcurrentServerRunner spyRunner = spy(runner);
//         // When / Then
//         IOException thrown = assertThrows(IOException.class, spyRunner::stop);
//         assertEquals("listener failure", thrown.getMessage());
//         // Listener close is attempted exactly once.
//         verify(mockListener, times(1)).close();
//         // accept() must not be invoked, therefore no client.close() calls.
//         verify(spyRunner, never()).accept(ArgumentMatchers.any());
//         verify(mockClient1, never()).close();
//         verify(mockClient2, never()).close();
//     }

    /* --------------------------------------------------------------
    Listener unchecked exception propagation – accept must NOT be invoked
    --------------------------------------------------------------
     */
//     @Test
//     void stopShouldPropagateUncheckedExceptionFromListener_withoutVisitingClients() {
//         // Arrange
//         doThrow(new IllegalStateException("illegal state")).when(mockListener).close();
//         TestConcurrentServerRunner spyRunner = spy(runner);
//         // When / Then
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, spyRunner::stop);
//         assertEquals("illegal state", thrown.getMessage());
//         // Listener close invoked once.
//         verify(mockListener, times(1)).close();
//         // accept() must never be called.
//         verify(spyRunner, never()).accept(ArgumentMatchers.any());
//         // No client close attempts.
//         verify(mockClient1, never()).close();
//         verify(mockClient2, never()).close();
//     }

    /* --------------------------------------------------------------
    accept() throws RuntimeException – listener must be closed first
    --------------------------------------------------------------
     */
//     @Test
//     void stopShouldPropagateRuntimeExceptionFromAccept_afterListenerClose() {
//         // Arrange
//         TestConcurrentServerRunner spyRunner = spy(runner);
//         doThrow(new IllegalStateException("accept failure")).when(spyRunner).accept(ArgumentMatchers.any());
//         // When / Then
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, spyRunner::stop);
//         assertEquals("accept failure", thrown.getMessage());
//         // Listener close must happen before the exception propagates.
//         verify(mockListener, times(1)).close();
//         // accept() is invoked (and throws).
//         verify(spyRunner, times(1)).accept(ArgumentMatchers.any());
//         // No client.close() should be called because accept never visited them.
//         verify(mockClient1, never()).close();
//         verify(mockClient2, never()).close();
//     }

    /* --------------------------------------------------------------
    accept() throws an Error – listener must be closed first
    --------------------------------------------------------------
     */
//     @Test
//     void stopShouldPropagateErrorFromAccept_afterListenerClose() {
//         // Arrange
//         TestConcurrentServerRunner spyRunner = spy(runner);
//         doThrow(new OutOfMemoryError("OOM")).when(spyRunner).accept(ArgumentMatchers.any());
//         // When / Then
//         OutOfMemoryError thrown = assertThrows(OutOfMemoryError.class, spyRunner::stop);
//         assertEquals("OOM", thrown.getMessage());
//         // Listener must be closed before the error propagates.
//         verify(mockListener, times(1)).close();
//         // accept() is invoked and throws.
//         verify(spyRunner, times(1)).accept(ArgumentMatchers.any());
//         // No client.close() should be called.
//         verify(mockClient1, never()).close();
//         verify(mockClient2, never()).close();
//     }

    /* --------------------------------------------------------------
    No registered clients – accept is called but visits nothing
    --------------------------------------------------------------
     */
//     @Test
//     void stopWithNoClientsInvokesListenerAndAcceptOnly() throws IOException {
//         // Create a runner with an empty client list.
//         TestConcurrentServerRunner emptyRunner = new TestConcurrentServerRunner(mockListener, directExecutor);
//         TestConcurrentServerRunner spyRunner = spy(emptyRunner);
//         // When
//         spyRunner.stop();
//         // Then
//         verify(mockListener, times(1)).close();
//         verify(spyRunner, times(1)).accept(ArgumentMatchers.any());
//         verify(mockClient1, never()).close();
//         verify(mockClient2, never()).close();
//     }

    /* --------------------------------------------------------------
    Client close throws unchecked exception – only first client visited
    --------------------------------------------------------------
     */
//     @Test
//     void stopShouldPropagateRuntimeExceptionFromClientClose_afterFirstClient() {
//         // Arrange: first client throws, second client should never be visited.
//         doThrow(new RuntimeException("client1 failure")).when(mockClient1).close();
//         // When / Then
//         RuntimeException thrown = assertThrows(RuntimeException.class, runner::stop);
//         assertEquals("client1 failure", thrown.getMessage());
//         // Listener must be closed.
//         verify(mockListener, times(1)).close();
//         // First client close attempted.
//         verify(mockClient1, times(1)).close();
//         // Second client never visited.
//         verify(mockClient2, never()).close();
//     }

    /* --------------------------------------------------------------
    Null listener – NPE expected
    --------------------------------------------------------------
     */
//     @Test
//     void stopWithNullListenerShouldThrowNullPointerException() {
//         // Create a runner with a null listener via a dedicated subclass.
//         NullListenerRunner nullRunner = new NullListenerRunner(directExecutor);
//         // When / Then
//         assertThrows(NullPointerException.class, nullRunner::stop);
//     }

    @Override
    public void run() {
        // Not required for the stop‑related tests.
    }
}