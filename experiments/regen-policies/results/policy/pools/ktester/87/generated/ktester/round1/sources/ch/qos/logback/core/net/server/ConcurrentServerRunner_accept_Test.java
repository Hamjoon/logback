package ch.qos.logback.core.net.server;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.Executor;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.ArgumentMatchers.argThat;

@ExtendWith(MockitoExtension.class)
class ConcurrentServerRunner_accept_Test {

    /**
     * Simple executor that runs tasks synchronously.
     */
    private static final Executor SAME_THREAD_EXECUTOR = Runnable::run;

    /**
     * The concrete runner used in the tests.
     */
    private TestConcurrentServerRunner runner;

    /**
     * Mocked visitor that will be passed to {@code accept}.
     */
    @Mock
    private ClientVisitor<MockClient> visitor;

    /**
     * Minimal concrete implementation of {@link ConcurrentServerRunner}
     * required for the test suite.  The {@code configureClient} method is a
     * no‑op because client configuration is irrelevant for the {@code accept}
     * behaviour under test.
     */
    private static class TestConcurrentServerRunner extends ConcurrentServerRunner<MockClient> {

        TestConcurrentServerRunner(ServerListener<MockClient> listener, Executor executor) {
            super(listener, executor);
        }

        @Override
        protected boolean configureClient(MockClient client) {
            // No special configuration needed for the tests.
            return true;
        }
    }

    /**
     * Very small mock client implementation used only for identification in
     * assertions.  It implements {@link Client} (which extends {@link Runnable}).
     */
    private static class MockClient implements Client {

        private final String id;

        MockClient() {
            this.id = "client-" + System.nanoTime();
        }

        MockClient(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return "MockClient[" + id + "]";
        }

        // Runnable method
        @Override
        public void run() {
            // no‑op for the tests
        }

        // The {@code Client} interface may define additional lifecycle methods.
        // They are provided here as simple stubs without @Override to avoid
        // compilation issues if the interface does not declare them.
        public void close() {
        }

        public void start() {
        }

        public boolean isRunning() {
            return false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The listener is not used by the {@code accept} method, but the
        // constructor requires a non‑null instance.
        ServerListener<MockClient> dummyListener = mock(ServerListener.class);
        runner = new TestConcurrentServerRunner(dummyListener, SAME_THREAD_EXECUTOR);
        // Spy on the runner so that we can verify calls to {@code addError}.
        runner = spy(runner);
    }

    /**
     * Utility method that uses reflection to set the private {@code clients}
     * collection inside {@link ConcurrentServerRunner}.  The actual field name
     * in Logback's implementation is {@code clients}; if the name changes,
     * the test will fail with a clear exception.
     */
    private static void setPrivateClientsField(ConcurrentServerRunner<?> runner, Collection<?> clients) throws Exception {
        Field field = runner.getClass().getSuperclass().getDeclaredField("clients");
        field.setAccessible(true);
        field.set(runner, new ArrayList<>(clients));
    }

    /**
     * Verifies that {@code accept} invokes {@code visitor.visit} for every
     * client currently registered with the runner.
     */
    @Test
    void accept_visitsAllClients() throws Exception {
        List<MockClient> clientList = new ArrayList<>();
        clientList.add(new MockClient("c1"));
        clientList.add(new MockClient("c2"));
        clientList.add(new MockClient("c3"));
        setPrivateClientsField(runner, clientList);
        runner.accept(visitor);
        for (MockClient client : clientList) {
            verify(visitor, times(1)).visit(client);
        }
        verifyNoMoreInteractions(visitor);
    }

    /**
     * Verifies that a {@link RuntimeException} thrown by the visitor is caught,
     * logged via {@code addError}, and does not prevent subsequent clients from
     * being visited.
     */
    @Test
    void accept_handlesVisitorRuntimeException() throws Exception {
        MockClient badClient = new MockClient("bad");
        MockClient goodClient = new MockClient("good");
        List<MockClient> clientList = List.of(badClient, goodClient);
        setPrivateClientsField(runner, clientList);
        RuntimeException boom = new RuntimeException("boom");
        doThrow(boom).when(visitor).visit(badClient);
        doNothing().when(visitor).visit(goodClient);
        runner.accept(visitor);
        verify(visitor).visit(badClient);
        verify(visitor).visit(goodClient);
        String expectedMessagePart = badClient.toString() + ": ";
        verify(runner, times(1)).addError(argThat(msg -> msg != null && msg.contains(expectedMessagePart)));
    }

    /**
     * Single client, visitor does not throw – expect exactly one visit and no error logging.
     */
    @Test
    void accept_singleClient_noException() throws Exception {
        MockClient client = new MockClient("single");
        setPrivateClientsField(runner, List.of(client));
        runner.accept(visitor);
        verify(visitor, times(1)).visit(client);
        verify(runner, never()).addError(anyString());
        verifyNoMoreInteractions(visitor);
    }

    /**
     * Multiple clients, visitor does not throw – each client must be visited once, no errors.
     */
    @Test
    void accept_multipleClients_noException() throws Exception {
        List<MockClient> clients = List.of(new MockClient("c1"), new MockClient("c2"), new MockClient("c3"));
        setPrivateClientsField(runner, clients);
        runner.accept(visitor);
        for (MockClient c : clients) {
            verify(visitor, times(1)).visit(c);
        }
        verify(runner, never()).addError(anyString());
        verifyNoMoreInteractions(visitor);
    }

    /**
     * Visitor throws a RuntimeException for the first client – error is logged and the second client is still visited.
     */
    @Test
    void accept_visitorThrowsOnFirstClient_continues() throws Exception {
        MockClient bad = new MockClient("bad");
        MockClient good = new MockClient("good");
        setPrivateClientsField(runner, List.of(bad, good));
        RuntimeException boom = new RuntimeException("boom");
        doThrow(boom).when(visitor).visit(bad);
        doNothing().when(visitor).visit(good);
        runner.accept(visitor);
        verify(visitor).visit(bad);
        verify(visitor).visit(good);
        String expectedPart = bad.toString() + ": ";
        verify(runner, times(1)).addError(argThat(msg -> msg != null && msg.contains(expectedPart) && msg.contains(boom.getMessage())));
    }

    /**
     * Mixed success/failure – first client fails, second succeeds, no further errors.
     */
    @Test
    void accept_mixedSuccessAndFailure() throws Exception {
        MockClient first = new MockClient("first");
        MockClient second = new MockClient("second");
        setPrivateClientsField(runner, List.of(first, second));
        RuntimeException ex = new RuntimeException("first fails");
        doThrow(ex).when(visitor).visit(first);
        doNothing().when(visitor).visit(second);
        runner.accept(visitor);
        verify(visitor).visit(first);
        verify(visitor).visit(second);
        String expectedPart = first.toString() + ": ";
        verify(runner, times(1)).addError(argThat(msg -> msg != null && msg.contains(expectedPart) && msg.contains(ex.getMessage())));
    }

    /**
     * Empty client collection – visitor should never be invoked and no errors logged.
     */
    @Test
    void accept_emptyClientCollection() throws Exception {
        setPrivateClientsField(runner, List.of());
        runner.accept(visitor);
        verifyNoInteractions(visitor);
        verify(runner, never()).addError(anyString());
    }
}
