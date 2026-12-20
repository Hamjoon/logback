package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.boolex.EvaluationException;
import jakarta.mail.MessagingException;
import jakarta.mail.Transport;
import jakarta.mail.internet.MimeMessage;
import java.util.concurrent.*;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_append_Test {

    // -----------------------------------------------------------------------
    private TestAppender appender;

    @Mock
    private Discriminator<String> discriminator;

    @Mock
    private EventEvaluator<String> evaluator;

    @Mock
    private CyclicBufferTracker<String> cbTracker;

    @Mock
    private Context context;

    // not used in sync mode
    @Mock
    private ExecutorService executorService;

    // dummy future for async submission
    @Mock
    private Future<?> future;

    /**
     * Minimal concrete subclass that provides no‑op implementations for the
     * abstract methods of {@link SMTPAppenderBase}.  The {@code sendBuffer}
     * method is overridden to capture its arguments for verification.
     */
    private static class TestAppender extends SMTPAppenderBase<String> {

        private boolean sendBufferCalled = false;

        private CyclicBuffer<String> sentBuffer = null;

        private String sentLastEvent = null;

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            // keep it simple for the tests
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // not needed for these tests
            return null;
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // not needed for these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op – we are testing only the control flow in append()
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<String> cb, String lastEventObject) {
            // no‑op – not exercised in these tests
        }

        @Override
        @SuppressWarnings("null")
        protected void sendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
            // Capture the arguments so the test can assert on them
            this.sendBufferCalled = true;
            this.sentBuffer = cb;
            this.sentLastEvent = lastEventObject;
        }

        // Helper getters for the test assertions
        boolean isSendBufferCalled() {
            return sendBufferCalled;
        }

        CyclicBuffer<String> getSentBuffer() {
            return sentBuffer;
        }

        String getSentLastEvent() {
            return sentLastEvent;
        }

        /**
         * Expose the protected {@code asynchronousSendingFuture} for verification.
         */
        Future<?> getAsynchronousSendingFuture() {
            return asynchronousSendingFuture;
        }
    }

    /**
     * Variant of {@link TestAppender} whose {@code sendBuffer} throws an exception.
     */
    private static class TestAppenderThrowingSendBuffer extends TestAppender {

        @Override
        protected void sendBuffer(CyclicBuffer<String> cb, String lastEventObject) {
            throw new RuntimeException("sendBuffer failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a concrete instance of the abstract class
        appender = spy(new TestAppender());
        // Wire the mocked collaborators
        appender.setDiscriminator(discriminator);
        appender.setEvaluator(evaluator);
        appender.setCyclicBufferTracker(cbTracker);
        appender.setContext(context);
        when(context.getExecutorService()).thenReturn(executorService);
        appender.setName("TEST-APPENDER");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions for a clean next test
        reset(discriminator, evaluator, cbTracker, context, executorService);
    }

    // -----------------------------------------------------------------------
    private static Object getPrivateField(Object target, String name) throws Exception {
        var field = target.getClass().getSuperclass().getDeclaredField(name);
        field.setAccessible(true);
        return field.get(target);
    }

    private static void setPrivateField(Object target, String name, Object value) throws Exception {
        var field = target.getClass().getSuperclass().getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    private static Object getStaticField(Class<?> clazz, String name) throws Exception {
        var field = clazz.getDeclaredField(name);
        field.setAccessible(true);
        return field.get(null);
    }

    @Test
    void append_whenCheckEntryConditionsIsFalse_returnsEarly() {
        // GIVEN
        doReturn(false).when(appender).checkEntryConditions();
        // WHEN
        appender.append("event");
        // THEN
        verify(appender, times(1)).checkEntryConditions();
        verifyNoMoreInteractions(discriminator, evaluator, cbTracker);
        assertFalse(appender.isSendBufferCalled(), "sendBuffer must not be called when entry conditions fail");
    }

    @Test
    void append_whenEvaluatorTrueAndSynchronousSending_sendsBufferAndClearsOriginal() {
        // GIVEN
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(true);
        // force synchronous path
        appender.setAsynchronousSending(false);
        // Prepare a real CyclicBuffer with some content
        CyclicBuffer<String> originalBuffer = new CyclicBuffer<>(10);
        originalBuffer.add("first");
        originalBuffer.add("second");
        when(cbTracker.getOrCreate(eq("key"), anyLong())).thenReturn(originalBuffer);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("key");
        // WHEN
        appender.append("event");
        // THEN
        // 1. The original buffer must be cleared
        assertEquals(0, originalBuffer.length(), "Original buffer should be cleared after cloning");
        // 2. sendBuffer must have been invoked with a clone that still contains the data
        assertTrue(appender.isSendBufferCalled(), "sendBuffer should have been called");
        CyclicBuffer<String> sentBuffer = appender.getSentBuffer();
        assertNotNull(sentBuffer, "Sent buffer must not be null");
        assertEquals(2, sentBuffer.length(), "Sent buffer (clone) must retain the original elements");
        assertEquals("first", sentBuffer.get(0));
        assertEquals("second", sentBuffer.get(1));
        // 3. Verify interactions with collaborators
        verify(discriminator, times(1)).getDiscriminatingValue("event");
        verify(cbTracker, times(1)).getOrCreate(eq("key"), anyLong());
        verify(evaluator, times(1)).evaluate("event");
        verify(cbTracker, times(1)).removeStaleComponents(anyLong());
        // eventMarksEndOfLife returns false
        verify(cbTracker, never()).endOfLife(anyString());
    }

    @Test
    void append_whenCheckEntryConditionsIsTrue_continuesProcessing() {
        doReturn(true).when(appender).checkEntryConditions();
        // minimal stubbing to avoid NPE later
        when(discriminator.getDiscriminatingValue(anyString())).thenReturn("k");
        when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(new CyclicBuffer<>(10));
        when(evaluator.evaluate(anyString())).thenReturn(false);
        appender.append("event");
        verify(appender).checkEntryConditions();
        verify(discriminator).getDiscriminatingValue("event");
        verify(cbTracker).getOrCreate(eq("k"), anyLong());
        verify(evaluator).evaluate("event");
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenEvaluatorReturnsFalse_doesNotSendAndKeepsBuffer() {
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(false);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("key");
        CyclicBuffer<String> buffer = new CyclicBuffer<>(10);
        buffer.add("a");
        when(cbTracker.getOrCreate(eq("key"), anyLong())).thenReturn(buffer);
        appender.append("event");
        assertFalse(appender.isSendBufferCalled(), "sendBuffer must not be called");
        assertEquals(1, buffer.length(), "Original buffer must retain its element");
        verify(cbTracker).removeStaleComponents(anyLong());
    }

    // -----------------------------------------------------------------------
//     @Test
//     void append_whenEvaluatorTrueAndAsynchronousSending_submitsSenderRunnable() {
//         doReturn(true).when(appender).checkEntryConditions();
//         when(evaluator.evaluate("event")).thenReturn(true);
//         // async path
//         appender.setAsynchronousSending(true);
//         when(discriminator.getDiscriminatingValue("event")).thenReturn("key");
//         CyclicBuffer<String> original = new CyclicBuffer<>(10);
//         original.add("x");
//         when(cbTracker.getOrCreate(eq("key"), anyLong())).thenReturn(original);
//         // Mockito needs an explicit cast here because of generic capture
//         when(executorService.submit(any(Runnable.class))).thenReturn((Future<?>) future);
//         appender.append("event");
//         // original cleared
//         assertEquals(0, original.length());
//         // no direct sendBuffer call
//         assertFalse(appender.isSendBufferCalled(), "sendBuffer must NOT be called in async mode");
//         // future stored
//         assertSame(future, appender.getAsynchronousSendingFuture(), "asynchronousSendingFuture should hold the Future returned by executor");
//         verify(executorService).submit(any(Runnable.class));
//         verify(cbTracker).removeStaleComponents(anyLong());
//     }

    // -----------------------------------------------------------------------
    @Test
    void append_whenEvaluatorThrowsEvaluationException_incrementsErrorCountAndLogs() {
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenThrow(new EvaluationException("boom"));
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        // spy to capture addError call
        doNothing().when(appender).addError(anyString(), any(Throwable.class));
        appender.append("event");
        // errorCount is private – use reflection to assert it increased to 1
        int errorCount = (int) getPrivateField(appender, "errorCount");
        assertEquals(1, errorCount, "errorCount should be incremented");
        verify(appender).addError(startsWith("SMTPAppender's EventEvaluator threw an Exception-"), any(EvaluationException.class));
        verify(cbTracker).removeStaleComponents(anyLong());
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenEventMarksEndOfLifeTrue_callsEndOfLife() {
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(false);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("key");
        when(cbTracker.getOrCreate(eq("key"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        // force end‑of‑life true
        doReturn(true).when(appender).eventMarksEndOfLife("event");
        appender.append("event");
        verify(cbTracker).endOfLife("key");
        verify(cbTracker).removeStaleComponents(anyLong());
    }

    @Test
    void append_whenEventMarksEndOfLifeFalse_doesNotCallEndOfLife() {
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(false);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("key");
        when(cbTracker.getOrCreate(eq("key"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        doReturn(false).when(appender).eventMarksEndOfLife("event");
        appender.append("event");
        verify(cbTracker, never()).endOfLife(anyString());
        verify(cbTracker).removeStaleComponents(anyLong());
    }

    // -----------------------------------------------------------------------
    @Test
    void append_alwaysInvokesRemoveStaleComponents() {
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(false);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        appender.append("event");
        verify(cbTracker).removeStaleComponents(anyLong());
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenStatusLoggingNotDue_doesNotLogAndKeepsDelay() throws Exception {
        // manipulate internal timing fields via reflection
        setPrivateField(appender, "lastTrackerStatusPrint", System.currentTimeMillis());
        // 5 min
        setPrivateField(appender, "delayBetweenStatusMessages", 300_000L);
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(false);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        // spy addInfo
        doNothing().when(appender).addInfo(anyString());
        appender.append("event");
        verify(appender, never()).addInfo(anyString());
        long delay = (long) getPrivateField(appender, "delayBetweenStatusMessages");
        assertEquals(300_000L, delay, "delayBetweenStatusMessages must stay unchanged");
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenStatusLoggingDue_andDelayBelowMax_logsAndMultipliesDelay() throws Exception {
        // set last print far in the past
        setPrivateField(appender, "lastTrackerStatusPrint", 0L);
        // small delay so multiplication stays below max
        setPrivateField(appender, "delayBetweenStatusMessages", 1_000L);
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(false);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        when(cbTracker.getComponentCount()).thenReturn(42);
        // spy addInfo
        doNothing().when(appender).addInfo(anyString());
        appender.append("event");
        verify(appender).addInfo(contains("42"));
        long newDelay = (long) getPrivateField(appender, "delayBetweenStatusMessages");
        assertEquals(4_000L, newDelay, "delay should be multiplied by 4");
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenStatusLoggingDue_andDelayAtOrAboveMax_logsWithoutChangingDelay() throws Exception {
        setPrivateField(appender, "lastTrackerStatusPrint", 0L);
        // set delay to a value >= MAX_DELAY_BETWEEN_STATUS_MESSAGES
        long max = (long) getStaticField(SMTPAppenderBase.class, "MAX_DELAY_BETWEEN_STATUS_MESSAGES");
        setPrivateField(appender, "delayBetweenStatusMessages", max);
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(false);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        when(cbTracker.getComponentCount()).thenReturn(7);
        doNothing().when(appender).addInfo(anyString());
        appender.append("event");
        verify(appender).addInfo(contains("7"));
        long newDelay = (long) getPrivateField(appender, "delayBetweenStatusMessages");
        assertEquals(max, newDelay, "delay must remain unchanged when already at max");
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenDiscriminatorIsNull_throwsNullPointerException() {
        appender.setDiscriminator(null);
        doReturn(true).when(appender).checkEntryConditions();
        assertThrows(NullPointerException.class, () -> appender.append("event"));
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenCyclicBufferTrackerIsNull_throwsNullPointerException() {
        appender.setCyclicBufferTracker(null);
        doReturn(true).when(appender).checkEntryConditions();
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        assertThrows(NullPointerException.class, () -> appender.append("event"));
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenSubAppendThrowsRuntimeException_propagates() {
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(false);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        // make subAppend throw
        doThrow(new RuntimeException("boom")).when(appender).subAppend(any(), eq("event"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append("event"));
        assertEquals("boom", ex.getMessage());
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenEvaluatorThrowsRuntimeException_propagates() {
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenThrow(new RuntimeException("eval"));
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append("event"));
        assertEquals("eval", ex.getMessage());
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenExecutorRejectsSubmission_propagatesRejectedExecutionException() {
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(true);
        appender.setAsynchronousSending(true);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        when(executorService.submit(any(Runnable.class))).thenThrow(new RejectedExecutionException("full"));
        assertThrows(RejectedExecutionException.class, () -> appender.append("event"));
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenSendBufferThrowsException_propagates() {
        // use a subclass that throws from sendBuffer
        TestAppenderThrowingSendBuffer throwingAppender = spy(new TestAppenderThrowingSendBuffer());
        throwingAppender.setDiscriminator(discriminator);
        throwingAppender.setEvaluator(evaluator);
        throwingAppender.setCyclicBufferTracker(cbTracker);
        throwingAppender.setContext(context);
        throwingAppender.setAsynchronousSending(false);
        throwingAppender.setName("THROWING");
        when(context.getExecutorService()).thenReturn(executorService);
        doReturn(true).when(throwingAppender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(true);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        assertThrows(RuntimeException.class, () -> throwingAppender.append("event"));
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenEventMarksEndOfLifeThrowsRuntimeException_propagates() {
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(false);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        doThrow(new RuntimeException("eol")).when(appender).eventMarksEndOfLife("event");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append("event"));
        assertEquals("eol", ex.getMessage());
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenCbTrackerEndOfLifeThrowsRuntimeException_propagates() {
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(false);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        doReturn(true).when(appender).eventMarksEndOfLife("event");
        doThrow(new RuntimeException("endOfLife")).when(cbTracker).endOfLife("k");
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append("event"));
        assertEquals("endOfLife", ex.getMessage());
    }

    // -----------------------------------------------------------------------
    @Test
    void append_whenRemoveStaleComponentsThrowsRuntimeException_propagates() {
        doReturn(true).when(appender).checkEntryConditions();
        when(evaluator.evaluate("event")).thenReturn(false);
        when(discriminator.getDiscriminatingValue("event")).thenReturn("k");
        when(cbTracker.getOrCreate(eq("k"), anyLong())).thenReturn(new CyclicBuffer<>(10));
        doThrow(new RuntimeException("stale")).when(cbTracker).removeStaleComponents(anyLong());
        RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append("event"));
        assertEquals("stale", ex.getMessage());
    }
}