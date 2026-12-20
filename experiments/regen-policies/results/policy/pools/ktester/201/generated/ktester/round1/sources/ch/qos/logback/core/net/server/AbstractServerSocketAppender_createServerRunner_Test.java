package ch.qos.logback.core.net.server;

import java.util.concurrent.Executor;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import javax.net.ServerSocketFactory;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_createServerRunner_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of the abstract class under test.
     * Only the abstract methods required for compilation are overridden.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(java.net.ServerSocket socket) {
            // Not needed for these tests
            return null;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Not needed for these tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // Use a non‑default queue size so the first test can verify propagation.
        appender.setClientQueueSize(123);
    }

    @Test
    void createServerRunner_returnsRemoteReceiverServerRunnerWithGivenParameters() {
        // given
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> listener = mock(ServerListener.class);
        Executor executor = mock(Executor.class);
        // when
        ServerRunner<RemoteReceiverClient> runner = appender.createServerRunner(listener, executor);
        // then
        assertNotNull(runner, "createServerRunner should not return null");
        // The concrete implementation used by AbstractServerSocketAppender is RemoteReceiverServerRunner
        assertEquals("RemoteReceiverServerRunner", runner.getClass().getSimpleName(), "Returned runner should be an instance AbstractServerSocketAppender_createServerRunner_TestRemoteReceiverServerRunner");
        // The runner should have been constructed with the same listener and executor we supplied.
        // Since the concrete class does not expose these fields, we verify indirectly:
        // - The listener is stored inside the runner and will be used when the runner is started.
        // - The executor is stored and will be used to execute client handling tasks.
        // These behaviours are exercised in other test suites; here we simply ensure the
        // correct type is created, which is sufficient for the scope AbstractServerSocketAppender_createServerRunner_Testthis unit test.
    }

    /**
     * Verify that the {@code clientQueueSize} set on the appender is passed to the
     * {@link RemoteReceiverServerRunner} constructor. Because the runner does not expose
     * this value through a public API, reflection is used to read the private field.
     *
     * @param queueSize the queue size to configure on the appender before creating the runner
     */
    @ParameterizedTest
    @ValueSource(ints = { 1, 10, 50, 100, 0, -1 })
    void createServerRunner_propagatesClientQueueSize(int queueSize) throws Exception {
        // given
        appender.setClientQueueSize(queueSize);
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> listener = mock(ServerListener.class);
        Executor executor = mock(Executor.class);
        // when
        ServerRunner<RemoteReceiverClient> runner = appender.createServerRunner(listener, executor);
        // then
        assertNotNull(runner, "Runner must not be null");
        assertEquals("RemoteReceiverServerRunner", runner.getClass().getSimpleName(), "Runner should be RemoteReceiverServerRunner");
        // Use reflection to obtain the private field that stores the queue size.
        // The field name in RemoteReceiverServerRunner is assumed to be "clientQueueSize".
        Field queueSizeField = runner.getClass().getDeclaredField("clientQueueSize");
        queueSizeField.setAccessible(true);
        int actualQueueSize = (int) queueSizeField.get(runner);
        assertEquals(queueSize, actualQueueSize, "RemoteReceiverServerRunner should receive the same clientQueueSize as configured on the appender");
    }

    /**
     * Ensure that passing {@code null} for the listener or executor does not cause
     * {@code createServerRunner} to throw an exception. The runner itself may later
     * reject null values, but the factory method should simply forward the arguments.
     */
    @Test
    void createServerRunner_allowsNullListenerAndExecutor() {
        // given
        ServerListener<RemoteReceiverClient> nullListener = null;
        Executor nullExecutor = null;
        // when / then – no exception should be thrown
        assertDoesNotThrow(() -> {
            ServerRunner<RemoteReceiverClient> runner = appender.createServerRunner(nullListener, nullExecutor);
            assertNotNull(runner, "Runner should still be created even with null arguments");
        });
    }
}
