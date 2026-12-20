package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.util.CloseUtil;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.Future;
import static org.mockito.Mockito.*;
import java.util.concurrent.TimeUnit;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_stop_Test {

    @Mock
    private PreSerializationTransformer<String> mockPst;

    private TestAppender appender;

    /**
     * Minimal concrete implementation used only for testing.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        private final PreSerializationTransformer<String> pst;

        TestAppender(PreSerializationTransformer<String> pst) {
            // Use the protected no‑arg constructor which creates default factories.
            super();
            this.pst = pst;
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return pst;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing needed for the test.
        }

        /**
         * The default {@code start()} implementation in {@link AbstractSocketAppender}
         * tries to establish a real socket connection; for unit‑testing we only need
         * the {@code started} flag to be {@code true}.  Overriding {@code start()}
         * forces the appender into the started state without performing any network
         * operations.
         *
         * Additionally, the {@code stop()} implementation expects a non‑null {@code task}
         * field.  The {@code stopChangesStartedState} test calls {@code start()} and then
         * {@code stop()} without manually providing a task, so we create a harmless
         * {@link Future} instance here to avoid a {@link NullPointerException}.
         */
        @Override
        public void start() {
            // Let the superclass perform its generic start‑up logic (context handling, etc.).
            super.start();
            // Force the started flag to true – it is declared {@code protected} in
            // {@link ch.qos.logback.core.AppenderBase}, so we can access it directly.
            this.started = true;
            // Provide a dummy Future so that stop() can safely call cancel().
            // This is only needed for the test that checks state transition.
            try {
                Field taskField = AbstractSocketAppender.class.getDeclaredField("task");
                taskField.setAccessible(true);
                Future<Object> dummyFuture = new Future<Object>() {

                    @Override
                    public boolean cancel(boolean mayInterruptIfRunning) {
                        return true;
                    }

                    @Override
                    public boolean isCancelled() {
                        return false;
                    }

                    @Override
                    public boolean isDone() {
                        return false;
                    }

                    @Override
                    public Object get() {
                        return null;
                    }

                    @Override
                    public Object get(long timeout, TimeUnit unit) {
                        return null;
                    }
                };
                taskField.set(this, dummyFuture);
            } catch (ReflectiveOperationException e) {
                // If reflection fails, let the test fail naturally – this should never happen.
                throw new RuntimeException(e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance before each test.
        appender = new TestAppender(mockPst);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender.isStarted()) {
            // In the "task‑null" test we deliberately provoke an NPE; ignore it here.
            try {
                appender.stop();
            } catch (Exception ignored) {
            }
        }
    }

    @Test
    @DisplayName("stop() does nothing when the appender has not been started")
    void stopDoesNotThrowWhenNotStarted() {
        // The appender is freshly created and therefore not started.
        assertFalse(appender.isStarted(), "Appender should not be started before the test");
        // The stop method must return silently without throwing any exception.
        assertDoesNotThrow(() -> appender.stop(), "Calling stop() on a non‑started appender should not throw");
    }

    @Test
    @DisplayName("stop() changes started state from true to false")
    void stopChangesStartedState() {
        // Start the appender.  Our overridden start() method forces the started flag
        // to true without opening a real socket and also supplies a dummy task.
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started after start()");
        // Now stop it and verify the state transition.
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should no longer be started after stop()");
    }

    /* --------------------------------------------------------------
     *  Group: stop() when appender is started with active socket and task
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("stop() closes socket, cancels task and marks appender as stopped")
    void stopClosesSocketAndCancelsTaskWhenStarted() throws Exception {
        // ---- prepare mocks -------------------------------------------------
        Socket mockSocket = mock(Socket.class);
        @SuppressWarnings("unchecked")
        Future<Object> mockTask = mock(Future.class);
        // ---- make the appender appear started --------------------------------
        // calling start() would try to open a real socket; we set the flag directly.
        Field startedField = AbstractSocketAppender.class.getSuperclass().getDeclaredField(// AppenderBase.started
        "started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true);
        // ---- inject the mocked socket and task via reflection -----------------
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);
        Field taskField = AbstractSocketAppender.class.getDeclaredField("task");
        taskField.setAccessible(true);
        taskField.set(appender, mockTask);
        // ---- mock static CloseUtil -------------------------------------------
        try (MockedStatic<CloseUtil> mockedClose = mockStatic(CloseUtil.class)) {
            // act
            appender.stop();
            // ---- verify interactions -----------------------------------------
            mockedClose.verify(() -> CloseUtil.closeQuietly(mockSocket), times(1));
            verify(mockTask, times(1)).cancel(true);
        }
        // ---- final state ------------------------------------------------------
        assertFalse(appender.isStarted(), "Appender should no longer be started after stop()");
    }

    /* --------------------------------------------------------------
     *  Group: stop() when appender is started but task is null
     * -------------------------------------------------------------- */
    @Test
    @DisplayName("stop() throws NullPointerException when task is null")
    void stopThrowsWhenTaskIsNull() throws Exception {
        // ---- prepare a mock socket -------------------------------------------
        Socket mockSocket = mock(Socket.class);
        // ---- make the appender appear started --------------------------------
        Field startedField = AbstractSocketAppender.class.getSuperclass().getDeclaredField(// AppenderBase.started
        "started");
        startedField.setAccessible(true);
        startedField.setBoolean(appender, true);
        // ---- inject the socket; leave task as null ---------------------------
        Field socketField = AbstractSocketAppender.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        socketField.set(appender, mockSocket);
        // task field is already null for a fresh instance; ensure it explicitly
        Field taskField = AbstractSocketAppender.class.getDeclaredField("task");
        taskField.setAccessible(true);
        taskField.set(appender, null);
        // ---- mock static CloseUtil to verify it is still called before NPE ---
        try (MockedStatic<CloseUtil> mockedClose = mockStatic(CloseUtil.class)) {
            NullPointerException npe = assertThrows(NullPointerException.class, () -> appender.stop(), "Expected NPE because task is null");
            assertNotNull(npe, "Exception should be non‑null");
            // CloseUtil should have been invoked before the NPE occurs
            mockedClose.verify(() -> CloseUtil.closeQuietly(mockSocket), times(1));
        }
    }
}
