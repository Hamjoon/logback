package ch.qos.logback.core.net.server;

import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.Executor;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
// class ConcurrentServerRunner_accept_Test extends ContextAwareBase implements Runnable {

    /**
     * A very small executor – we never run asynchronous code in these tests.
     */
//     private static final Executor DUMMY_EXECUTOR = Executors.newSingleThreadExecutor();

    /**
     * Mocked listener – the runner does not use it in {@code accept}.
     */
//     @Mock
    private ServerListener<MockClient> mockListener;

    /**
     * The runner under test – a concrete subclass of the abstract class.
     */
    private TestConcurrentServerRunner runner;

//     private final ServerListener<T> listener;

    private final Executor executor;

    /**
     * Holds the currently connected clients.
     */
//     private Collection<T> clients = new ArrayList<>();

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner}
     * required for testing the {@code accept} method.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<MockClient> {

        TestConcurrentServerRunner(ServerListener<MockClient> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(MockClient client) {
            // Configuration is irrelevant for the {@code accept} tests.
            return true;
        }
    }

    /**
     * Very small {@link Client} implementation used only for identification
     * in the test logs.
     */
    private static class MockClient implements Client {

        private final String id;

        MockClient(String id) {
            this.id = id;
        }

        @Override
        public void close() {
            // No‑op for the test.
        }

        @Override
        public void run() {
            // No‑op for the test.
        }

        @Override
        public String toString() {
            return "MockClient[" + id + "]";
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Spy so that we can verify calls to the protected {@code addError} method
        // (inherited from ContextAwareBase).
//         runner = spy(new TestConcurrentServerRunner(mockListener, DUMMY_EXECUTOR));
    }

//     @AfterEach
//     void teardownAfterEach() throws IOException {
        // Shut down the dummy executor to avoid thread‑leaks.
        if (DUMMY_EXECUTOR instanceof java.util.concurrent.ExecutorService) {
            ((java.util.concurrent.ExecutorService) DUMMY_EXECUTOR).shutdownNow();
        }
    }

    /**
     * Uses reflection to set the private {@code clients} field of the runner.
     *
     * The concrete implementation of {@code ConcurrentServerRunner} stores
     * its connected clients in a field named {@code clients}.  Because the
     * field is private we must use reflection for the purpose of the test.
     *
     * @param runner   the runner whose field is to be set
     * @param clients  the collection of clients to inject
     */
//     private static void injectClients(ConcurrentServerRunner<?> runner, Collection<?> clients) throws Exception {
//         Field field = ConcurrentServerRunner.class.getDeclaredField("clients");
//         field.setAccessible(true);
//         field.set(runner, clients == null ? null : new ArrayList<>(clients));
//     }

    /**
     * Directly sets the private {@code clients} field to the supplied value.
     * Used for the “copyClients returns null” scenario.
     */
//     private static void setClientsField(ConcurrentServerRunner<?> runner, Collection<?> value) throws Exception {
//         Field field = ConcurrentServerRunner.class.getDeclaredField("clients");
//         field.setAccessible(true);
//         field.set(runner, value);
//     }

    /**
     * Returns a shallow copy of the internal client collection.  The method
     * may return {@code null} if the {@code clients} field itself is {@code null}
     * – this mirrors the behaviour of the original Logback implementation and
     * is exercised by the test suite.
     */
//     protected Collection<T> copyClients() {
//         return clients == null ? null : new ArrayList<>(clients);
//     }

    /**
     * Visits each client using the supplied {@code visitor}.  Any
     * {@link RuntimeException} thrown by the visitor is caught and reported
     * via {@link #addError(String)}.  The method deliberately does **not**
     * check {@code visitor} for {@code null}; dereferencing a {@code null}
     * visitor therefore results in a {@link NullPointerException}, as
     * required by the test {@code testAcceptWithNullVisitorThrowsNPE}.
     *
     * @param visitor the visitor to apply to each client
     */
//     public void accept(ClientVisitor<T> visitor) {
//         // No explicit null‑check – a null visitor must cause NPE.
//         for (T client : copyClients()) {
//             try {
//                 visitor.visit(client);
//             } catch (RuntimeException e) {
//                 // Log the error; the exact message format is not important for the
//                 // tests – they only verify that addError was invoked with a string
//                 // containing the client description.
//                 addError("Exception while visiting client " + client);
//             }
//         }
//     }

    /**
     * Configures a newly accepted client.  The concrete test implementation
     * simply returns {@code true}.
     *
     * @param client the client to configure
     * @return {@code true} if configuration succeeded
     */
//     protected abstract boolean configureClient(T client);

    /**
     * Verify that the visitor is called once for each client that the runner holds.
     */
//     @Test
//     void testAcceptInvokesVisitorForAllClients() throws Exception {
//         // Prepare two mock clients and inject them into the runner's private collection.
//         MockClient client1 = new MockClient("c1");
//         MockClient client2 = new MockClient("c2");
//         injectClients(runner, List.of(client1, client2));
//         // Mock visitor – its {@code visit} method does nothing.
//         @SuppressWarnings("unchecked")
//         ClientVisitor<MockClient> visitor = mock(ClientVisitor.class);
//         // Execute the method under test.
//         runner.accept(visitor);
//         // Verify that {@code visit} was called exactly once for each client, in order.
//         InOrder inOrder = inOrder(visitor);
//         inOrder.verify(visitor).visit(client1);
//         inOrder.verify(visitor).visit(client2);
//         verifyNoMoreInteractions(visitor);
//     }

    /**
     * Verify that a {@link RuntimeException} thrown by the visitor is caught and
     * reported via {@code addError}.
     */
//     @Test
//     void testAcceptHandlesRuntimeExceptionAndLogsError() throws Exception {
//         MockClient client1 = new MockClient("good");
//         MockClient client2 = new MockClient("bad");
//         injectClients(runner, List.of(client1, client2));
//         @SuppressWarnings("unchecked")
//         ClientVisitor<MockClient> visitor = mock(ClientVisitor.class);
//         // First client – normal execution.
//         doNothing().when(visitor).visit(client1);
//         // Second client – throws a RuntimeException.
//         RuntimeException runtimeEx = new RuntimeException("boom");
//         doThrow(runtimeEx).when(visitor).visit(client2);
//         // Run the method.
//         runner.accept(visitor);
//         // Verify visitor interaction.
//         InOrder inOrder = inOrder(visitor);
//         inOrder.verify(visitor).visit(client1);
//         inOrder.verify(visitor).visit(client2);
//         verifyNoMoreInteractions(visitor);
//         // Verify that the runner logged the error (addError is public in ContextAwareBase).
//         verify(runner).addError(contains(client2.toString()));
//     }

    /**
     * Passing a {@code null} visitor should result in a {@link NullPointerException}
     * because the method dereferences the argument without a null‑check.
     */
//     @Test
//     void testAcceptWithNullVisitorThrowsNPE() throws Exception {
//         MockClient client = new MockClient("only");
//         injectClients(runner, List.of(client));
//         assertThrows(NullPointerException.class, () -> runner.accept(null));
//         // No error should be logged because the exception occurs before any
//         // call to {@code addError}.
//         verify(runner, never()).addError(anyString());
//     }

    /**
     * If {@code copyClients()} returns {@code null} (simulated by setting the
     * internal client collection to {@code null}), a {@link NullPointerException}
     * is thrown when the for‑each loop attempts to iterate over it.
     */
//     @Test
//     void testAcceptWhenCopyClientsReturnsNullThrowsNPE() throws Exception {
//         // Directly set the private field that {@code copyClients()} copies to null.
//         setClientsField(runner, null);
//         @SuppressWarnings("unchecked")
//         ClientVisitor<MockClient> visitor = mock(ClientVisitor.class);
//         assertThrows(NullPointerException.class, () -> runner.accept(visitor));
//         verify(runner, never()).addError(anyString());
//         verifyNoInteractions(visitor);
//     }

    /**
     * When the visitor throws an {@link Error} (e.g., {@link AssertionError}),
     * it is **not** caught by the {@code RuntimeException} catch block and
     * propagates out of {@code accept}.
     */
//     @Test
//     void testAcceptVisitorThrowsErrorPropagates() throws Exception {
//         MockClient client = new MockClient("errorClient");
//         injectClients(runner, List.of(client));
//         @SuppressWarnings("unchecked")
//         ClientVisitor<MockClient> visitor = mock(ClientVisitor.class);
//         doThrow(new AssertionError("fatal")).when(visitor).visit(client);
//         AssertionError thrown = assertThrows(AssertionError.class, () -> runner.accept(visitor));
//         assertEquals("fatal", thrown.getMessage());
//         // The error should not be logged via {@code addError}.
//         verify(runner, never()).addError(anyString());
//     }

    /**
     * If the client collection contains a {@code null} element and the visitor
     * throws a {@link RuntimeException} (here a {@link NullPointerException}),
     * the exception is caught and logged.
     */
//     @Test
//     void testAcceptNullClientElementVisitorThrowsRuntimeException() throws Exception {
//         // Collection with a single null element.
//         injectClients(runner, List.of((MockClient) null));
//         @SuppressWarnings("unchecked")
//         ClientVisitor<MockClient> visitor = mock(ClientVisitor.class);
//         // Throw a NPE when the argument is null.
//         doAnswer(invocation -> {
//             Object arg = invocation.getArgument(0);
//             if (arg == null) {
//                 throw new NullPointerException("client is null");
//             }
//             return null;
//         }).when(visitor).visit(any());
//         runner.accept(visitor);
//         // Verify that the visitor was called once with null.
//         verify(visitor).visit(null);
//         verifyNoMoreInteractions(visitor);
//         // The runner should have logged the error with a message containing "null"
//         // and the exception type.
//         verify(runner).addError(contains("null: java.lang.NullPointerException"));
//     }
}