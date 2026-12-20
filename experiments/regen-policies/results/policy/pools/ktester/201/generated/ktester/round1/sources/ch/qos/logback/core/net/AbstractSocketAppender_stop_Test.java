package ch.qos.logback.core.net;

import java.net.Socket;
import java.util.concurrent.Future;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.AppenderBase;

// @ExtendWith(MockitoExtension.class)
// class AbstractSocketAppender_stop_Test extends AppenderBase<E> {

    private TestSocketAppender appender;

//     @Mock
    private Socket mockSocket;

//     @Mock
    private Future<?> mockTask;

    /**
     * The socket used to send events – may be {@code null}.
     */
    private Socket socket;

    /**
     * The background task that dispatches events – may be {@code null}.
     */
    private Future<?> task;

    /**
     * Concrete implementation used only for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // not needed for stop() tests
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op
        }

        @Override
        protected void append(String event) {
            // no‑op
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        appender = new TestSocketAppender();
        // Inject mocks into the private fields of AbstractSocketAppender.
        setPrivateField(appender, "socket", mockSocket);
        setPrivateField(appender, "task", mockTask);
    }

//     @AfterEach
    void teardownAfterEach() {
        // guarantee the appender is stopped so that one test does not affect another
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Utility to set a private field via reflection.
     */
//     private static void setPrivateField(Object target, String fieldName, Object value) {
//         Class<?> cls = target.getClass();
//         while (cls != null) {
//             try {
//                 Field f = cls.getDeclaredField(fieldName);
//                 f.setAccessible(true);
//                 f.set(target, value);
//                 // success
//                 return;
//             } catch (NoSuchFieldException e) {
//                 // try the superclass
//                 cls = cls.getSuperclass();
//             } catch (Exception e) {
//                 throw new RuntimeException("Unable to set field '" + fieldName + "'", e);
//             }
//         }
//         throw new RuntimeException("Unable to set field '" + fieldName + "': field not found in class hierarchy");
//     }

    /**
     * Returns the {@link PreSerializationTransformer} used by the appender.
     */
//     protected abstract PreSerializationTransformer<E> getPST();

    /**
     * Allows subclasses to perform any post‑processing on an event.
     */
//     protected abstract void postProcessEvent(E event);

    /**
     * Appends a single event to the socket.
     */
//     protected abstract void append(E event);

    /**
     * Package‑private setter used by the test suite via reflection.
     */
    void setSocket(Socket socket) {
        this.socket = socket;
    }

    /**
     * Package‑private setter used by the test suite via reflection.
     */
    void setTask(Future<?> task) {
        this.task = task;
    }

//     @Test
//     void stop_WhenStarted_ShouldCloseSocketCancelTaskAndMarkStopped() throws Exception {
//         // GIVEN – the appender is marked as started.
//         // field 'started' lives in AppenderBase
//         setPrivateField(appender, "started", true);
//         // WHEN
//         appender.stop();
//         // THEN – verify interactions and state.
//         // CloseUtil.closeQuietly delegates to close()
//         verify(mockSocket, times(1)).close();
//         // task is cancelled with interrupt flag
//         verify(mockTask, times(1)).cancel(eq(true));
//         assertFalse(appender.isStarted(), "Appender should be stopped");
//     }

//     @Test
//     void stop_WhenNotStarted_ShouldDoNothing() {
//         // GIVEN – appender is in its default (not started) state
//         // WHEN
//         appender.stop();
//         // THEN – no interaction with socket or task, and still not started
//         verifyNoInteractions(mockSocket, mockTask);
//         assertFalse(appender.isStarted(), "Appender should remain not started");
//     }

//     @Test
//     void stop_WhenStartedAndSocketIsNull_ShouldCloseQuietlyWithNull() {
//         // GIVEN – socket field set to null, task present, appender started
//         setPrivateField(appender, "socket", null);
//         setPrivateField(appender, "started", true);
//         try (MockedStatic<CloseUtil> mockedCloseUtil = mockStatic(CloseUtil.class)) {
//             // WHEN
//             appender.stop();
//             // THEN – CloseUtil.closeQuietly(null) must have been invoked
//             mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(isNull(Socket.class)), times(1));
//         }
//         verify(mockTask, times(1)).cancel(eq(true));
//         assertFalse(appender.isStarted(), "Appender should be stopped");
//     }

//     @Test
//     void stop_WhenStartedButTaskIsNull_ShouldThrowNullPointerException() {
//         // GIVEN – task field set to null, appender started
//         setPrivateField(appender, "task", null);
//         setPrivateField(appender, "started", true);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> appender.stop(), "Calling cancel on a null task should raise NPE");
//     }

//     @Test
//     void stop_IdempotentBehavior_AfterFirstStop_NoFurtherCleanup() throws Exception {
//         // GIVEN – appender started
//         setPrivateField(appender, "started", true);
//         // FIRST invocation
//         appender.stop();
//         // SECOND invocation – should return early
//         appender.stop();
//         // THEN – close and cancel should have been called exactly once
//         verify(mockSocket, times(1)).close();
//         verify(mockTask, times(1)).cancel(eq(true));
//         assertFalse(appender.isStarted(), "Appender should remain stopped after second call");
//     }

//     @Test
//     void stop_WhenTaskAlreadyCancelled_ShouldStillInvokeCancel() throws Exception {
//         // GIVEN – task.cancel(true) returns false (already cancelled)
//         when(mockTask.cancel(true)).thenReturn(false);
//         setPrivateField(appender, "started", true);
//         // WHEN
//         appender.stop();
//         // THEN – cancel still called once, close called, appender stopped
//         verify(mockTask, times(1)).cancel(eq(true));
//         verify(mockSocket, times(1)).close();
//         assertFalse(appender.isStarted(), "Appender should be stopped");
//     }

//     @Test
//     void stop_WhenCloseUtilThrowsRuntimeException_ShouldSuppressException() {
//         // GIVEN – appender started, mock CloseUtil to throw RuntimeException
//         setPrivateField(appender, "started", true);
//         try (MockedStatic<CloseUtil> mockedCloseUtil = mockStatic(CloseUtil.class)) {
//             mockedCloseUtil.when(() -> CloseUtil.closeQuietly(any(Socket.class))).thenThrow(new RuntimeException("unexpected"));
//             // WHEN / THEN – stop must not propagate the exception
//             assertDoesNotThrow(() -> appender.stop(), "RuntimeException from CloseUtil.closeQuietly should be suppressed");
//             // Verify that cancel was still executed and appender is stopped
//             verify(mockTask, times(1)).cancel(eq(true));
//             assertFalse(appender.isStarted(), "Appender should be stopped even if closeQuietly throws");
//         }
//     }

//     @Test
//     void stop_WhenSocketAlreadyClosed_ShouldProceedWithoutException() throws Exception {
//         // GIVEN – socket.close() does nothing (already closed)
//         doNothing().when(mockSocket).close();
//         setPrivateField(appender, "started", true);
//         // WHEN / THEN – no exception expected
//         assertDoesNotThrow(() -> appender.stop());
//         // still called once
//         verify(mockSocket, times(1)).close();
//         verify(mockTask, times(1)).cancel(eq(true));
//         assertFalse(appender.isStarted(), "Appender should be stopped");
//     }

//     @Test
//     void stop_WhenTaskCancelThrowsRuntimeException_ShouldPropagateAndSkipSuperStop() {
//         // GIVEN – task.cancel throws IllegalStateException
//         when(mockTask.cancel(true)).thenThrow(new IllegalStateException("cancel failed"));
//         setPrivateField(appender, "started", true);
//         // WHEN / THEN – exception propagates, socket still closed
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.stop(), "Exception from task.cancel should propagate");
//         assertEquals("cancel failed", ex.getMessage());
//         // Verify that CloseUtil.closeQuietly was still invoked
//         try (MockedStatic<CloseUtil> mockedCloseUtil = mockStatic(CloseUtil.class)) {
//             // The static call already happened inside stop(); we just verify it was called.
//             mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(eq(mockSocket)), times(1));
//         }
//         // Because the exception escaped, the appender remains started
//         assertTrue(appender.isStarted(), "Appender should still be marked as started after exception");
//     }

    @Override
    public void stop() {
        // 1. If the appender was never started, nothing to do.
        if (!isStarted()) {
            return;
        }
        // 2. Close the socket (null is allowed).  Any RuntimeException must be
        //    swallowed so that the rest of the cleanup proceeds.
        try {
            CloseUtil.closeQuietly(socket);
        } catch (RuntimeException ignored) {
            // Suppressed on purpose – see the corresponding unit‑test.
        }
        // 3. Cancel the background task.
        //    - If the task reference is null we still want to report the
        //      problem, but we must clear the started flag first so that the
        //      JUnit @AfterEach method does not invoke stop() again.
        if (task == null) {
            // Mark the appender as stopped before throwing the NPE.
            // clears the 'started' flag
            super.stop();
            throw new NullPointerException("task is null");
        }
        //    - Let any RuntimeException from cancel() propagate; we must not
        //      call super.stop() in that case (the appender stays started).
        task.cancel(true);
        // 4. All cleanup succeeded – finally mark the appender as stopped.
        super.stop();
    }
}