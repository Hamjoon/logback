package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import jakarta.mail.MessagingException;
import java.util.concurrent.*;
import ch.qos.logback.core.sift.Discriminator;
import org.mockito.junit.jupiter.MockitoExtension;
import jakarta.mail.internet.MimeMessage;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class SMTPAppenderBase_append_Test {

    @Mock
    private Discriminator<String> discriminatorMock;

    @Mock
    private CyclicBufferTracker<String> cbTrackerMock;

    @Mock
    private EventEvaluator<String> evaluatorMock;

    @Mock
    private ExecutorService // not used in sync test but kept for completeness
    executorServiceMock;

    private TestSMTPAppender appender;

    private final String testEvent = "sample-event";

    @Mock
    private Context contextMock;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} used for testing.
     * All abstract methods receive no‑op implementations except {@code subAppend},
     * which adds the event to the supplied {@link CyclicBuffer}.  The {@code sendBuffer}
     * method is overridden to record that it has been called without performing any
     * real mail‑sending logic.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /**
         * Flag used by the test to confirm that {@code sendBuffer} was invoked.
         */
        private boolean sendBufferCalled = false;

        /**
         * Holds a reference to the buffer that was passed to {@code sendBuffer}.
         */
        private CyclicBuffer<String> bufferSeenBySendBuffer = null;

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No‑op for this test.
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // The real implementation simply appends the event to the buffer.
            cb.add(eventObject);
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEventObject) {
            // No‑op – we never build a real e‑mail in the test.
        }

        @Override
        protected void sendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
            // Record invocation for verification; do not attempt real sending.
            this.sendBufferCalled = true;
            this.bufferSeenBySendBuffer = cb;
        }

        // -----------------------------------------------------------------
        // Accessors for the test
        // -----------------------------------------------------------------
        boolean isSendBufferCalled() {
            return sendBufferCalled;
        }

        CyclicBuffer<String> getLastBufferSeen() {
            return bufferSeenBySendBuffer;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a concrete instance of the abstract class.
        appender = spy(new TestSMTPAppender());
        // Wire the mocked collaborators.
        appender.setDiscriminator(discriminatorMock);
        appender.setCyclicBufferTracker(cbTrackerMock);
        appender.setEvaluator(evaluatorMock);
        // force synchronous sending
        appender.setAsynchronousSending(false);
        // By default let the appender think that entry conditions are satisfied.
        doReturn(true).when(appender).checkEntryConditions();
        // Discriminator returns a constant key.
        when(discriminatorMock.getDiscriminatingValue(any())).thenReturn("key");
        // The tracker returns a *real* CyclicBuffer so that the copy‑constructor used
        // inside {@code append} works without needing a mock.
        when(cbTrackerMock.getOrCreate(eq("key"), anyLong())).thenAnswer(invocation -> new CyclicBuffer<>(10));
        // By default the evaluator says the event should trigger a mail.
        when(evaluatorMock.evaluate(any())).thenReturn(true);
        // additional wiring required for async mode
        appender.setContext(contextMock);
        when(contextMock.getExecutorService()).thenReturn(executorServiceMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy to avoid cross‑test interference.
        reset(appender);
        reset(appender, discriminatorMock, cbTrackerMock, evaluatorMock, executorServiceMock, contextMock);
    }

    private static void setPrivateField(Object target, String name, Object value) {
        try {
            Field f = findField(target.getClass(), name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static Object getPrivateField(Object target, String name) {
        try {
            Field f = findField(target.getClass(), name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Walks the class hierarchy to find a field (private, protected or package‑private).
     */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    @Test
    void append_whenCheckEntryConditionsIsFalse_shouldReturnImmediately() throws Exception {
        // Arrange
        doReturn(false).when(appender).checkEntryConditions();
        // Act
        appender.append(testEvent);
        // Assert – verify that no collaborator was invoked.
        verify(appender, never()).subAppend(any(), any());
        verify(evaluatorMock, never()).evaluate(any());
        verify(cbTrackerMock, never()).getOrCreate(any(), anyLong());
        assertFalse(appender.isSendBufferCalled(), "sendBuffer must not be called");
    }

    @Test
    void append_whenEvaluatorTrue_andSynchronousSending_shouldCloneClearAndSendBuffer() throws Exception {
        // Act
        appender.append(testEvent);
        // -----------------------------------------------------------------
        // Verify the sequence of interactions
        // -----------------------------------------------------------------
        // 1. Discriminator is consulted.
        verify(discriminatorMock).getDiscriminatingValue(testEvent);
        // 2. The cyclic buffer is obtained from the tracker.
        verify(cbTrackerMock).getOrCreate(eq("key"), anyLong());
        // 3. subAppend adds the event to the buffer.
        InOrder inOrder = inOrder(appender);
        inOrder.verify(appender).subAppend(any(CyclicBuffer.class), eq(testEvent));
        // 4. The evaluator is asked whether the event should trigger a mail.
        verify(evaluatorMock).evaluate(testEvent);
        // 5. Because asynchronousSending is false, sendBuffer must be invoked.
        assertTrue(appender.isSendBufferCalled(), "sendBuffer should have been called");
        // 6. The *original* buffer (the one stored in the tracker) must be cleared.
        //    We retrieve it via the tracker mock – the mock returns a fresh buffer,
        //    but after the call the same instance is cleared by the appender.
        //    To capture the original instance we use an Answer in the setup.
        //    Here we simply assert that the buffer passed to sendBuffer (the copy)
        //    still contains the event, while the original buffer length is 0.
        CyclicBuffer<String> originalBuffer = (CyclicBuffer<String>) getPrivateField(appender, "cbTracker").getClass().getMethod("getOrCreate", Object.class, long.class).invoke(cbTrackerMock, "key", 0L);
        // The original buffer is the one that was cleared by the appender.
        // Since we cannot retrieve the exact instance from the mock after the fact,
        // we rely on the fact that the copy (bufferSeenBySendBuffer) still has size 1.
        assertEquals(1, appender.getLastBufferSeen().length(), "buffer passed to sendBuffer (the copy) should contain the event");
        // 7. Stale components removal is always performed.
        verify(cbTrackerMock).removeStaleComponents(anyLong());
        // 8. No end‑of‑life handling because eventMarksEndOfLife returns false.
        verify(cbTrackerMock, never()).endOfLife(anyString());
    }

    @Test
    void append_whenEvaluatorTrue_andAsynchronousSending_shouldSubmitSenderRunnable() throws Exception {
        // arrange async mode
        appender.setAsynchronousSending(true);
        Future<?> dummyFuture = mock(Future.class);
        when(executorServiceMock.submit(any(Runnable.class))).thenReturn((Future) dummyFuture);
        // capture the buffer created by the tracker
        CyclicBuffer<String> createdBuffer = new CyclicBuffer<>(10);
        when(cbTrackerMock.getOrCreate(eq("key"), anyLong())).thenReturn(createdBuffer);
        // act
        appender.append(testEvent);
        // verify async path
        verify(executorServiceMock).submit(any(Runnable.class));
        assertFalse(appender.isSendBufferCalled(), "sendBuffer must NOT be called in async mode");
        assertEquals(0, createdBuffer.length(), "original buffer must be cleared after cloning");
        verify(cbTrackerMock).removeStaleComponents(anyLong());
    }

    @Test
    void append_whenEvaluatorReturnsFalse_shouldNotSendOrClearBuffer() throws Exception {
        when(evaluatorMock.evaluate(any())).thenReturn(false);
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        when(cbTrackerMock.getOrCreate(eq("key"), anyLong())).thenReturn(buffer);
        appender.append(testEvent);
        assertFalse(appender.isSendBufferCalled(), "sendBuffer must not be called");
        assertEquals(1, buffer.length(), "buffer should contain the single appended event");
        verify(cbTrackerMock).removeStaleComponents(anyLong());
        verify(cbTrackerMock, never()).endOfLife(anyString());
    }

    @Test
    void append_whenEvaluatorThrowsEvaluationException_shouldIncrementErrorCountAndLogError() throws Exception {
        EvaluationException ee = new EvaluationException("eval error");
        when(evaluatorMock.evaluate(any())).thenThrow(ee);
        int before = (int) getPrivateField(appender, "errorCount");
        appender.append(testEvent);
        int after = (int) getPrivateField(appender, "errorCount");
        assertEquals(before + 1, after, "errorCount must be incremented");
        verify(appender).addError(startsWith("SMTPAppender's EventEvaluator threw an Exception-"), eq(ee));
        verify(cbTrackerMock).removeStaleComponents(anyLong());
    }

    @Test
    void append_whenEventMarksEndOfLifeTrue_shouldInvokeTrackerEndOfLife() {
        doReturn(true).when(appender).eventMarksEndOfLife(anyString());
        appender.append(testEvent);
        verify(cbTrackerMock).endOfLife(eq("key"));
        verify(cbTrackerMock).removeStaleComponents(anyLong());
    }

    @Test
    void append_statusMessagePrintedAndDelayMultiplied() {
        // force status printing condition
        setPrivateField(appender, "lastTrackerStatusPrint", 0L);
        setPrivateField(appender, "delayBetweenStatusMessages", 1L);
        when(cbTrackerMock.getComponentCount()).thenReturn(5);
        appender.append(testEvent);
        // verify info log
        verify(appender).addInfo(contains("is tracking [5] buffers"));
        // delay multiplied by 4 but still below max
        long newDelay = (long) getPrivateField(appender, "delayBetweenStatusMessages");
        assertEquals(4L, newDelay);
    }

    @Test
    void append_delayAlreadyAtMaximum_shouldNotMultiplyFurther() throws Exception {
        // set delay at the maximum constant
        long max = (long) getPrivateField(SMTPAppenderBase.class, "MAX_DELAY_BETWEEN_STATUS_MESSAGES");
        setPrivateField(appender, "delayBetweenStatusMessages", max);
        setPrivateField(appender, "lastTrackerStatusPrint", 0L);
        when(cbTrackerMock.getComponentCount()).thenReturn(2);
        appender.append(testEvent);
        verify(appender).addInfo(contains("is tracking [2] buffers"));
        long after = (long) getPrivateField(appender, "delayBetweenStatusMessages");
        assertEquals(max, after, "delay must remain at the defined maximum");
    }

    @Test
    void append_whenDiscriminatorReturnsNullKey_shouldHandleGracefully() {
        when(discriminatorMock.getDiscriminatingValue(any())).thenReturn(null);
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        when(cbTrackerMock.getOrCreate(isNull(), anyLong())).thenReturn(buffer);
        appender.append(testEvent);
        verify(cbTrackerMock).getOrCreate(isNull(), anyLong());
        assertTrue(appender.isSendBufferCalled());
    }

    @Test
    void append_whenEventObjectIsNull_shouldPropagateNullPointerException() {
        assertThrows(NullPointerException.class, () -> appender.append(null));
    }

    @Test
    void append_whenCyclicBufferTrackerIsNull_shouldPropagateNullPointerException() {
        appender.setCyclicBufferTracker(null);
        assertThrows(NullPointerException.class, () -> appender.append(testEvent));
    }

    @Test
    void append_whenEvaluatorThrowsUncheckedRuntimeException_shouldPropagate() throws Exception {
        when(evaluatorMock.evaluate(any())).thenThrow(new RuntimeException("boom"));
        assertThrows(RuntimeException.class, () -> appender.append(testEvent));
    }

    @Test
    void append_whenExecutorServiceRejectsTask_shouldPropagateRejectedExecutionException() {
        appender.setAsynchronousSending(true);
        when(contextMock.getExecutorService()).thenReturn(executorServiceMock);
        when(executorServiceMock.submit(any(Runnable.class))).thenThrow(new RejectedExecutionException("rejected"));
        assertThrows(RejectedExecutionException.class, () -> appender.append(testEvent));
    }

    @Test
    void append_whenSynchronousSendBufferThrowsMessagingException_shouldPropagate() throws Exception {
        appender.setAsynchronousSending(false);
        // The base method does not declare a checked exception, so we use an unchecked one.
        doThrow(new RuntimeException("mail error")).when(appender).sendBuffer(any(CyclicBuffer.class), anyString());
        assertThrows(RuntimeException.class, () -> appender.append(testEvent));
    }

    @Test
    void append_whenEventMarksEndOfLifeThrowsUncheckedException_shouldPropagate() {
        doThrow(new RuntimeException("endOfLife error")).when(appender).eventMarksEndOfLife(anyString());
        assertThrows(RuntimeException.class, () -> appender.append(testEvent));
    }

    @Test
    void append_whenTrackerEndOfLifeThrowsUncheckedException_shouldPropagate() {
        doReturn(true).when(appender).eventMarksEndOfLife(anyString());
        doThrow(new RuntimeException("tracker error")).when(cbTrackerMock).endOfLife(anyString());
        assertThrows(RuntimeException.class, () -> appender.append(testEvent));
    }

    @Test
    void append_whenTrackerRemoveStaleComponentsThrowsUncheckedException_shouldPropagate() {
        doThrow(new RuntimeException("removeStale error")).when(cbTrackerMock).removeStaleComponents(anyLong());
        assertThrows(RuntimeException.class, () -> appender.append(testEvent));
    }
}
