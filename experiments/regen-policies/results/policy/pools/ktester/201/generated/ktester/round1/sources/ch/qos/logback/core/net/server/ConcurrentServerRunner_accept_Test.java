package ch.qos.logback.core.net.server;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ConcurrentModificationException;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_accept_Test {

    /**
     * Mocked dependencies required by the runner.
     */
    @Mock
    private ServerListener<DummyClient> mockListener;

    @Mock
    private Executor mockExecutor;

    /**
     * The runner under test.
     */
    private TestConcurrentServerRunner runner;

    /**
     * Two dummy clients that will be stored inside the runner.
     */
    private DummyClient client1;

    private DummyClient client2;

    /* -------------------------------------------------------------
     *  Minimal client implementation
     * ------------------------------------------------------------- */
    private static class DummyClient implements Client {

        @Override
        public void run() {
            // no‑op for testing
        }

        @Override
        public void close() {
            // no‑op for testing
        }
    }

    /* -------------------------------------------------------------
     *  Concrete runner used for most tests
     * ------------------------------------------------------------- */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<DummyClient> {

        TestConcurrentServerRunner(ServerListener<DummyClient> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(DummyClient client) {
            return true;
        }
    }

    /* -------------------------------------------------------------
     *  Variants that manipulate copyClients()
     * ------------------------------------------------------------- */
    private static class DirectCopyRunner extends TestConcurrentServerRunner {

        DirectCopyRunner(ServerListener<DummyClient> listener, Executor executor) {
            super(listener, executor);
        }

        // Not annotated with @Override because the method is final in the
        // superclass (or not present). This provides the desired behaviour for
        // the test via reflection.
        protected Collection<DummyClient> copyClients() {
            try {
                Field f = ConcurrentServerRunner.class.getDeclaredField("clients");
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Collection<DummyClient> c = (Collection<DummyClient>) f.get(this);
                return c;
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static class NullCopyRunner extends TestConcurrentServerRunner {

        NullCopyRunner(ServerListener<DummyClient> listener, Executor executor) {
            super(listener, executor);
        }

        protected Collection<DummyClient> copyClients() {
            return null;
        }
    }

    private static class ExceptionCopyRunner extends TestConcurrentServerRunner {

        ExceptionCopyRunner(ServerListener<DummyClient> listener, Executor executor) {
            super(listener, executor);
        }

        protected Collection<DummyClient> copyClients() {
            throw new RuntimeException("copy failed");
        }
    }

    private static class NullElementCopyRunner extends TestConcurrentServerRunner {

        NullElementCopyRunner(ServerListener<DummyClient> listener, Executor executor) {
            super(listener, executor);
        }

        protected Collection<DummyClient> copyClients() {
            return Collections.singletonList(null);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        runner = new TestConcurrentServerRunner(mockListener, mockExecutor);
        client1 = new DummyClient();
        client2 = new DummyClient();
        Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<DummyClient> clients = (Collection<DummyClient>) clientsField.get(runner);
        if (clients == null) {
            clients = new ArrayList<>();
            clientsField.set(runner, clients);
        }
        clients.add(client1);
        clients.add(client2);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        try {
            runner.stop();
        } catch (IOException ignored) {
        }
        try {
            runner.stop();
        } catch (IOException ignored) {
        }
    }

    /* -------------------------------------------------------------
     *  Helper utilities
     * ------------------------------------------------------------- */
    private static void clearRunnerClients(ConcurrentServerRunner<?> runner) throws Exception {
        Field f = ConcurrentServerRunner.class.getDeclaredField("clients");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<?> coll = (Collection<?>) f.get(runner);
        if (coll != null) {
            coll.clear();
        }
    }

    private static void addClientsToRunner(ConcurrentServerRunner<?> runner, Client... clients) {
        try {
            Field f = ConcurrentServerRunner.class.getDeclaredField("clients");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Collection<Client> coll = (Collection<Client>) f.get(runner);
            if (coll == null) {
                coll = new ArrayList<>();
                f.set(runner, coll);
            }
            Collections.addAll(coll, clients);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void accept_invokesVisitorForAllClients() {
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> mockVisitor = mock(ClientVisitor.class);
        runner.accept(mockVisitor);
        verify(mockVisitor, times(1)).visit(client1);
        verify(mockVisitor, times(1)).visit(client2);
        verifyNoMoreInteractions(mockVisitor);
    }

    @Test
    void accept_recordsErrorWhenVisitorThrowsRuntimeException() {
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> mockVisitor = mock(ClientVisitor.class);
        RuntimeException runtimeEx = new RuntimeException("boom");
        doThrow(runtimeEx).when(mockVisitor).visit(client1);
        TestConcurrentServerRunner spyRunner = spy(runner);
        spyRunner.accept(mockVisitor);
        verify(mockVisitor, times(1)).visit(client1);
        verify(mockVisitor, times(1)).visit(client2);
        verify(spyRunner, times(1)).addError(contains(client1.toString()));
        verify(spyRunner, times(1)).addError(contains(runtimeEx.getMessage()));
    }

    /* -------------------------------------------------------------
     *  Visitor throws RuntimeException on the second client
     * ------------------------------------------------------------- */
    @Test
    void accept_recordsErrorWhenVisitorThrowsOnSecondClient() {
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> visitor = mock(ClientVisitor.class);
        RuntimeException ex = new RuntimeException("boom");
        doThrow(ex).when(visitor).visit(client2);
        TestConcurrentServerRunner spyRunner = spy(runner);
        spyRunner.accept(visitor);
        verify(visitor).visit(client1);
        verify(visitor).visit(client2);
        verify(spyRunner, times(1)).addError(contains(client2.toString()));
        verify(spyRunner, times(1)).addError(contains(ex.getMessage()));
    }

    /* -------------------------------------------------------------
     *  Empty client collection
     * ------------------------------------------------------------- */
//     @Test
//     void accept_withEmptyCollection_visitsNoClientsAndAddsNoError() {
//         clearRunnerClients(runner);
//         @SuppressWarnings("unchecked")
//         ClientVisitor<DummyClient> visitor = mock(ClientVisitor.class);
//         TestConcurrentServerRunner spyRunner = spy(runner);
//         spyRunner.accept(visitor);
//         verifyNoInteractions(visitor);
//         verify(spyRunner, never()).addError(anyString());
//     }

    /* -------------------------------------------------------------
     *  Null visitor argument
     * ------------------------------------------------------------- */
    @Test
    void accept_nullVisitor_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> runner.accept(null));
    }

    /* -------------------------------------------------------------
     *  Visitor throws RuntimeException on the first client only
     * ------------------------------------------------------------- */
    @Test
    void accept_visitorThrowsOnFirstClient_continuesWithSecond() {
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> visitor = mock(ClientVisitor.class);
        RuntimeException ex = new RuntimeException("first");
        doThrow(ex).when(visitor).visit(client1);
        TestConcurrentServerRunner spyRunner = spy(runner);
        spyRunner.accept(visitor);
        verify(visitor).visit(client1);
        verify(visitor).visit(client2);
        verify(spyRunner, times(1)).addError(contains(client1.toString()));
        verify(spyRunner, times(1)).addError(contains(ex.getMessage()));
        verify(spyRunner, never()).addError(contains(client2.toString()));
    }

    /* -------------------------------------------------------------
     *  Visitor throws RuntimeException for every client
     * ------------------------------------------------------------- */
    @Test
    void accept_visitorThrowsOnAllClients_logsErrorForEach() {
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> visitor = mock(ClientVisitor.class);
        RuntimeException ex1 = new RuntimeException("c1");
        RuntimeException ex2 = new RuntimeException("c2");
        doThrow(ex1).when(visitor).visit(client1);
        doThrow(ex2).when(visitor).visit(client2);
        TestConcurrentServerRunner spyRunner = spy(runner);
        spyRunner.accept(visitor);
        verify(visitor).visit(client1);
        verify(visitor).visit(client2);
        verify(spyRunner, times(1)).addError(contains(client1.toString()));
        verify(spyRunner, times(1)).addError(contains(ex1.getMessage()));
        verify(spyRunner, times(1)).addError(contains(client2.toString()));
        verify(spyRunner, times(1)).addError(contains(ex2.getMessage()));
    }

    /* -------------------------------------------------------------
     *  Visitor throws an Error (not RuntimeException)
     * ------------------------------------------------------------- */
    @Test
    void accept_visitorThrowsError_propagatesError() {
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> visitor = mock(ClientVisitor.class);
        Error err = new AssertionError("fatal");
        doThrow(err).when(visitor).visit(client1);
        TestConcurrentServerRunner spyRunner = spy(runner);
        AssertionError thrown = assertThrows(AssertionError.class, () -> spyRunner.accept(visitor));
        assertSame(err, thrown);
        verify(spyRunner, never()).addError(anyString());
        verify(visitor, never()).visit(client2);
    }

    /* -------------------------------------------------------------
     *  copyClients provides a snapshot – modifications after copy are ignored
     * ------------------------------------------------------------- */
    @Test
    void accept_modifyingRunnerAfterCopy_doesNotVisitNewClient() throws Exception {
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> visitor = mock(ClientVisitor.class);
        CountDownLatch firstVisitLatch = new CountDownLatch(1);
        doAnswer(invocation -> {
            firstVisitLatch.countDown();
            Thread.sleep(100);
            return null;
        }).when(visitor).visit(client1);
        ExecutorService exec = Executors.newSingleThreadExecutor();
        Future<?> future = exec.submit(() -> runner.accept(visitor));
        assertTrue(firstVisitLatch.await(1, TimeUnit.SECONDS));
        Field clientsField = ConcurrentServerRunner.class.getDeclaredField("clients");
        clientsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<DummyClient> clients = (Collection<DummyClient>) clientsField.get(runner);
        DummyClient newClient = new DummyClient();
        clients.add(newClient);
        future.get(2, TimeUnit.SECONDS);
        exec.shutdownNow();
        verify(visitor, times(1)).visit(client1);
        verify(visitor, times(1)).visit(client2);
        verify(visitor, never()).visit(newClient);
    }

    /* -------------------------------------------------------------
     *  copyClients returns null – expect NPE
     * ------------------------------------------------------------- */
    @Test
    void accept_copyClientsReturnsNull_throwsNullPointerException() {
        NullCopyRunner nullCopyRunner = new NullCopyRunner(mockListener, mockExecutor);
        addClientsToRunner(nullCopyRunner, client1, client2);
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> visitor = mock(ClientVisitor.class);
        assertThrows(NullPointerException.class, () -> nullCopyRunner.accept(visitor));
    }

    /* -------------------------------------------------------------
     *  copyClients throws RuntimeException – it propagates
     * ------------------------------------------------------------- */
    @Test
    void accept_copyClientsThrowsRuntimeException_propagates() {
        ExceptionCopyRunner excRunner = new ExceptionCopyRunner(mockListener, mockExecutor);
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> visitor = mock(ClientVisitor.class);
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> excRunner.accept(visitor));
        assertEquals("copy failed", thrown.getMessage());
    }

    /* -------------------------------------------------------------
     *  Collection contains a null client – visitor throws NPE which is caught
     * ------------------------------------------------------------- */
    @Test
    void accept_collectionWithNullClient_visitorThrowsNPE_logsError() {
        NullElementCopyRunner nullElemRunner = new NullElementCopyRunner(mockListener, mockExecutor);
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> visitor = mock(ClientVisitor.class);
        RuntimeException npe = new NullPointerException("null client");
        doThrow(npe).when(visitor).visit(null);
        TestConcurrentServerRunner spyRunner = spy(nullElemRunner);
        spyRunner.accept(visitor);
        verify(visitor).visit(null);
        verify(spyRunner, times(1)).addError(contains("null"));
        verify(spyRunner, times(1)).addError(contains(npe.getMessage()));
    }

    /* -------------------------------------------------------------
     *  Concurrent modification during iteration – expect CME
     * ------------------------------------------------------------- */
    @Test
    void accept_concurrentModificationDuringIteration_throwsConcurrentModificationException() throws Exception {
        DirectCopyRunner directRunner = new DirectCopyRunner(mockListener, mockExecutor);
        addClientsToRunner(directRunner, client1, client2);
        @SuppressWarnings("unchecked")
        ClientVisitor<DummyClient> visitor = mock(ClientVisitor.class);
        doAnswer(invocation -> {
            DummyClient extra = new DummyClient();
            Field f = ConcurrentServerRunner.class.getDeclaredField("clients");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Collection<DummyClient> coll = (Collection<DummyClient>) f.get(directRunner);
            coll.add(extra);
            return null;
        }).when(visitor).visit(client1);
        assertThrows(ConcurrentModificationException.class, () -> directRunner.accept(visitor));
    }
}