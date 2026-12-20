package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.concurrent.Executor;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_createServerRunner_Test {

    private TestAppender appender;

    private ServerListener<RemoteReceiverClient> listener;

    private Executor executor;

    // holds arguments passed to RemoteReceiverServerRunner ctor
    private List<Object> capturedConstructorArgs;

    /**
     * Simple mock implementation of {@link ServerListener} used only for identity comparison.
     */
//     private static class MockServerListener implements ServerListener<RemoteReceiverClient> {

//         @Override
//         public void acceptClient(RemoteReceiverClient client) {
//             // no‑op
//         }

        @Override
        public void close() {
            // no‑op
        }
    }

    /**
     * Minimal concrete subclass of {@link AbstractServerSocketAppender} that exposes the
     * {@code createServerRunner} method for testing and provides trivial implementations of
     * abstract members.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // a dummy transformer – the test never uses the result
            return event -> new byte[0];
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }

        /**
         * Public delegating method that simply forwards to the protected
         * {@code createServerRunner} implementation in the superclass.
         */
        ServerRunner<RemoteReceiverClient> invokeCreateServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return createServerRunner(listener, executor);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a simple mock listener – we only need its identity
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> mockListener = (ServerListener<RemoteReceiverClient>) Mockito.mock(ServerListener.class);
        listener = mockListener;
        // a dummy executor – only its identity matters for the test
        executor = Runnable::run;
        // instantiate the concrete test subclass and configure a non‑default client queue size
        appender = new TestAppender();
        appender.setClientQueueSize(256);
    }

    @Test
    void testCreateServerRunnerCreatesProperRunner() {
        // Capture the constructor arguments of RemoteReceiverServerRunner
        try (MockedConstruction<RemoteReceiverServerRunner> mocked = Mockito.mockConstruction(RemoteReceiverServerRunner.class, (mock, context) -> capturedConstructorArgs = (List<Object>) context.arguments())) {
            // invoke the protected method via the public delegating method in TestAppender
            ServerRunner<RemoteReceiverClient> runner = appender.invokeCreateServerRunner(listener, executor);
            // Verify that a RemoteReceiverServerRunner instance was created and returned
            assertNotNull(runner, "createServerRunner should not return null");
            assertEquals(1, mocked.constructed().size(), "Exactly one RemoteReceiverServerRunner should have been instantiated");
            // Verify constructor arguments
            assertSame(listener, capturedConstructorArgs.get(0), "First constructor argument must be the supplied listener");
            assertSame(executor, capturedConstructorArgs.get(1), "Second constructor argument must be the supplied executor");
            assertEquals(256, capturedConstructorArgs.get(2), "Third constructor argument must be the appender's clientQueueSize");
        }
    }

    /**
     * Negative test: passing {@code null} as the {@link ServerListener} must result in a
     * {@link NullPointerException}. The runner should never be instantiated.
     */
    @Test
    void testCreateServerRunner_NullListener_ThrowsNPE() {
        // Use a mock executor just to have a non‑null value for the second argument
        Executor mockExecutor = Mockito.mock(Executor.class);
        // Ensure that no RemoteReceiverServerRunner instance is created when listener is null
        try (MockedConstruction<RemoteReceiverServerRunner> mocked = Mockito.mockConstruction(RemoteReceiverServerRunner.class)) {
            NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.invokeCreateServerRunner(null, mockExecutor), "createServerRunner should throw NullPointerException when listener is null");
            // Optional: verify the exception message (depends on implementation; we only check it's thrown)
            assertNotNull(npe.getMessage());
            // No construction should have happened
            assertTrue(mocked.constructed().isEmpty(), "RemoteReceiverServerRunner must not be instantiated when listener is null");
        }
    }
}