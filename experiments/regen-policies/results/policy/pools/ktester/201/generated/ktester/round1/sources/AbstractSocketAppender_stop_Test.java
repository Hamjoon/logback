package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.net.Socket;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import org.mockito.MockedStatic;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_stop_Test {

    private TestSocketAppender appender;

    @Mock
    private Socket mockSocket;

    @Mock
    private Future<?> mockTask;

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

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSocketAppender();
        // Inject mocks into the private fields of AbstractSocketAppender.
        setPrivateField(appender, "socket", mockSocket);
        setPrivateField(appender, "task", mockTask);
    }

    @AfterEach
    void teardownAfterEach() {
        // guarantee the appender is stopped so that one test does not affect another
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                // success
                return;
            } catch (NoSuchFieldException e) {
                // try the superclass
                cls = cls.getSuperclass();
            } catch (Exception e) {
                throw new RuntimeException("Unable to set field '" + fieldName + "'", e);
            }
        }
        throw new RuntimeException("Unable to set field '" + fieldName + "': field not found in class hierarchy");
    }

    @Test
    void stop_WhenStarted_ShouldCloseSocketCancelTaskAndMarkStopped() throws Exception {
        // GIVEN – the appender is marked as started.
        // field 'started' lives in AppenderBase
        setPrivateField(appender, "started", true);
        // WHEN
        appender.stop();
        // THEN – verify interactions and state.
        // CloseUtil.closeQuietly delegates to close()
        verify(mockSocket, times(1)).close();
        // task is cancelled with interrupt flag
        verify(mockTask, times(1)).cancel(eq(true));
        assertFalse(appender.isStarted(), "Appender should be stopped");
    }

    @Test
    void stop_WhenNotStarted_ShouldDoNothing() {
        // GIVEN – appender is in its default (not started) state
        // WHEN
        appender.stop();
        // THEN – no interaction with socket or task, and still not started
        verifyNoInteractions(mockSocket, mockTask);
        assertFalse(appender.isStarted(), "Appender should remain not started");
    }

    @Test
    void stop_WhenStartedAndSocketIsNull_ShouldCloseQuietlyWithNull() {
        // GIVEN – socket field set to null, task present, appender started
        setPrivateField(appender, "socket", null);
        setPrivateField(appender, "started", true);
        try (MockedStatic<CloseUtil> mockedCloseUtil = mockStatic(CloseUtil.class)) {
            // WHEN
            appender.stop();
            // THEN – CloseUtil.closeQuietly(null) must have been invoked
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(isNull(Socket.class)), times(1));
        }
        verify(mockTask, times(1)).cancel(eq(true));
        assertFalse(appender.isStarted(), "Appender should be stopped");
    }

    @Test
    void stop_WhenStartedButTaskIsNull_ShouldThrowNullPointerException() {
        // GIVEN – task field set to null, appender started
        setPrivateField(appender, "task", null);
        setPrivateField(appender, "started", true);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.stop(), "Calling cancel on a null task should raise NPE");
    }

    @Test
    void stop_IdempotentBehavior_AfterFirstStop_NoFurtherCleanup() throws Exception {
        // GIVEN – appender started
        setPrivateField(appender, "started", true);
        // FIRST invocation
        appender.stop();
        // SECOND invocation – should return early
        appender.stop();
        // THEN – close and cancel should have been called exactly once
        verify(mockSocket, times(1)).close();
        verify(mockTask, times(1)).cancel(eq(true));
        assertFalse(appender.isStarted(), "Appender should remain stopped after second call");
    }

    @Test
    void stop_WhenTaskAlreadyCancelled_ShouldStillInvokeCancel() throws Exception {
        // GIVEN – task.cancel(true) returns false (already cancelled)
        when(mockTask.cancel(true)).thenReturn(false);
        setPrivateField(appender, "started", true);
        // WHEN
        appender.stop();
        // THEN – cancel still called once, close called, appender stopped
        verify(mockTask, times(1)).cancel(eq(true));
        verify(mockSocket, times(1)).close();
        assertFalse(appender.isStarted(), "Appender should be stopped");
    }

    @Test
    void stop_WhenCloseUtilThrowsRuntimeException_ShouldSuppressException() {
        // GIVEN – appender started, mock CloseUtil to throw RuntimeException
        setPrivateField(appender, "started", true);
        try (MockedStatic<CloseUtil> mockedCloseUtil = mockStatic(CloseUtil.class)) {
            mockedCloseUtil.when(() -> CloseUtil.closeQuietly(any(Socket.class))).thenThrow(new RuntimeException("unexpected"));
            // WHEN / THEN – stop must not propagate the exception
            assertDoesNotThrow(() -> appender.stop(), "RuntimeException from CloseUtil.closeQuietly should be suppressed");
            // Verify that cancel was still executed and appender is stopped
            verify(mockTask, times(1)).cancel(eq(true));
            assertFalse(appender.isStarted(), "Appender should be stopped even if closeQuietly throws");
        }
    }

    @Test
    void stop_WhenSocketAlreadyClosed_ShouldProceedWithoutException() throws Exception {
        // GIVEN – socket.close() does nothing (already closed)
        doNothing().when(mockSocket).close();
        setPrivateField(appender, "started", true);
        // WHEN / THEN – no exception expected
        assertDoesNotThrow(() -> appender.stop());
        // still called once
        verify(mockSocket, times(1)).close();
        verify(mockTask, times(1)).cancel(eq(true));
        assertFalse(appender.isStarted(), "Appender should be stopped");
    }

    @Test
    void stop_WhenTaskCancelThrowsRuntimeException_ShouldPropagateAndSkipSuperStop() {
        // GIVEN – task.cancel throws IllegalStateException
        when(mockTask.cancel(true)).thenThrow(new IllegalStateException("cancel failed"));
        setPrivateField(appender, "started", true);
        // WHEN / THEN – exception propagates, socket still closed
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> appender.stop(), "Exception from task.cancel should propagate");
        assertEquals("cancel failed", ex.getMessage());
        // Verify that CloseUtil.closeQuietly was still invoked
        try (MockedStatic<CloseUtil> mockedCloseUtil = mockStatic(CloseUtil.class)) {
            // The static call already happened inside stop(); we just verify it was called.
            mockedCloseUtil.verify(() -> CloseUtil.closeQuietly(eq(mockSocket)), times(1));
        }
        // Because the exception escaped, the appender remains started
        assertTrue(appender.isStarted(), "Appender should still be marked as started after exception");
    }
}
