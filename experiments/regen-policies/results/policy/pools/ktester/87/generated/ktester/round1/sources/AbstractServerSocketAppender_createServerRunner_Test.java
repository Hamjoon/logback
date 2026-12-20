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
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class AbstractServerSocketAppender_createServerRunner_Test {

    /* -------------------------------------------------------------
     *  Helper concrete implementation used by all test cases.
     * ------------------------------------------------------------- */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        private final int clientQueueSize;

        TestAppender(int clientQueueSize) {
            this.clientQueueSize = clientQueueSize;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for these tests
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for the test
        }

        @Override
        public int getClientQueueSize() {
            return clientQueueSize;
        }
    }

    /* -------------------------------------------------------------
     *  Tests that verify IllegalArgumentException for illegal queue sizes.
     * ------------------------------------------------------------- */
    @Nested
    @DisplayName("createServerRunner – exception cases (invalid clientQueueSize)")
    class ExceptionCases {

        @Test
        @DisplayName("clientQueueSize == 0 should cause IllegalArgumentException")
        void clientQueueSizeZero() {
            // GIVEN
            @SuppressWarnings("unchecked")
            ServerListener<RemoteReceiverClient> listener = mock(ServerListener.class);
            Executor executor = mock(Executor.class);
            // illegal size
            TestAppender appender = new TestAppender(0);
            // WHEN / THEN
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.createServerRunner(listener, executor), "Expected IllegalArgumentException for clientQueueSize == 0");
            assertTrue(ex.getMessage().contains("clientQueueSize"), "Exception message should mention clientQueueSize");
        }

        @Test
        @DisplayName("clientQueueSize == -5 should cause IllegalArgumentException")
        void clientQueueSizeNegative() {
            // GIVEN
            @SuppressWarnings("unchecked")
            ServerListener<RemoteReceiverClient> listener = mock(ServerListener.class);
            Executor executor = mock(Executor.class);
            // illegal size
            TestAppender appender = new TestAppender(-5);
            // WHEN / THEN
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.createServerRunner(listener, executor), "Expected IllegalArgumentException for negative clientQueueSize");
            assertTrue(ex.getMessage().contains("clientQueueSize"));
        }

        @Test
        @DisplayName("Both arguments null with invalid clientQueueSize (-1) should still throw IllegalArgumentException")
        void bothNullInvalidQueueSize() {
            // GIVEN
            // illegal size
            TestAppender appender = new TestAppender(-1);
            // WHEN / THEN
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> appender.createServerRunner(null, null), "Expected IllegalArgumentException even when listener/executor are null");
            assertTrue(ex.getMessage().contains("clientQueueSize"));
        }
    }

    /**
     * Supplies the normal (non‑exceptional) test matrix.
     */
    private static Stream<Arguments> normalCasesProvider() {
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> mockListener = mock(ServerListener.class);
        Executor mockExecutor = mock(Executor.class);
        return Stream.of(// Standard case – default queue size (100)
        Arguments.of("Standard case – default client queue size, non‑null listener & executor", AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE, mockListener, mockExecutor), // Custom queue size – 5
        Arguments.of("Custom client queue size (5) – non‑null listener & executor", 5, mockListener, mockExecutor), // Null listener – executor non‑null
        Arguments.of("Null listener – executor non‑null, default queue size", AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE, null, mockExecutor), // Null executor – listener non‑null
        Arguments.of("Null executor – listener non‑null, default queue size", AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE, mockListener, null), // Both arguments null
        Arguments.of("Both listener and executor null, default queue size", AbstractServerSocketAppender.DEFAULT_CLIENT_QUEUE_SIZE, null, null));
    }

    @Test
    void createServerRunner_returnsRemoteReceiverServerRunner_withProvidedDependencies() throws Exception {
        // GIVEN: a mock listener, a mock executor and a known client‑queue size
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> listener = mock(ServerListener.class);
        Executor executor = mock(Executor.class);
        final int expectedQueueSize = 77;
        TestAppender appender = new TestAppender(expectedQueueSize);
        // WHEN: the protected factory method is invoked
        ServerRunner<RemoteReceiverClient> runner = appender.createServerRunner(listener, executor);
        // THEN: a non‑null runner AbstractServerSocketAppender_createServerRunner_Testthe expected concrete type is returned
        assertNotNull(runner, "createServerRunner should not return null");
        assertEquals(RemoteReceiverServerRunner.class, runner.getClass(), "Expected a RemoteReceiverServerRunner instance");
        // AND: the runner holds the same listener and executor that were supplied
        // (RemoteReceiverServerRunner stores them in private fields; we verify via reflection)
        try {
            java.lang.reflect.Field listenerField = runner.getClass().getDeclaredField("listener");
            listenerField.setAccessible(true);
            Object actualListener = listenerField.get(runner);
            assertSame(listener, actualListener, "Listener should be the same instance supplied to createServerRunner");
            java.lang.reflect.Field executorField = runner.getClass().getDeclaredField("executor");
            executorField.setAccessible(true);
            Object actualExecutor = executorField.get(runner);
            assertSame(executor, actualExecutor, "Executor should be the same instance supplied to createServerRunner");
            java.lang.reflect.Field queueSizeField = runner.getClass().getDeclaredField("clientQueueSize");
            queueSizeField.setAccessible(true);
            int actualQueueSize = (int) queueSizeField.get(runner);
            assertEquals(expectedQueueSize, actualQueueSize, "clientQueueSize should match the value returned by getClientQueueSize()");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify internal state AbstractServerSocketAppender_createServerRunner_TestRemoteReceiverServerRunner via reflection", e);
        }
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the normal (non‑exceptional) flow.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalCasesProvider")
    @DisplayName("createServerRunner – normal cases")
    void createServerRunner_normalCases(String description, int clientQueueSize, ServerListener<RemoteReceiverClient> listener, Executor executor) throws Exception {
        // GIVEN
        TestAppender appender = new TestAppender(clientQueueSize);
        // WHEN
        ServerRunner<RemoteReceiverClient> runner = appender.createServerRunner(listener, executor);
        // THEN – runner type
        assertNotNull(runner, "createServerRunner must not return null");
        assertEquals(RemoteReceiverServerRunner.class, runner.getClass(), "Expected a RemoteReceiverServerRunner instance");
        // THEN – internal state (listener, executor, clientQueueSize) via reflection
        try {
            var listenerField = runner.getClass().getDeclaredField("listener");
            listenerField.setAccessible(true);
            Object actualListener = listenerField.get(runner);
            assertSame(listener, actualListener, "Listener field should reference the supplied instance (may be null)");
            var executorField = runner.getClass().getDeclaredField("executor");
            executorField.setAccessible(true);
            Object actualExecutor = executorField.get(runner);
            assertSame(executor, actualExecutor, "Executor field should reference the supplied instance (may be null)");
            var queueSizeField = runner.getClass().getDeclaredField("clientQueueSize");
            queueSizeField.setAccessible(true);
            int actualQueueSize = (int) queueSizeField.get(runner);
            assertEquals(clientQueueSize, actualQueueSize, "clientQueueSize must match the value returned by getClientQueueSize()");
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to verify internal state of RemoteReceiverServerRunner via reflection", e);
        }
    }
}
