package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.boolex.EvaluationException;
import jakarta.mail.MessagingException;
import jakarta.mail.Transport;
import jakarta.mail.internet.MimeMessage;
import java.util.concurrent.RejectedExecutionException;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_append_Test {

    // -------------------------------------------------------------------------
    private TestSMTPAppender<String> appender;

    @Mock
    private EventEvaluator<String> evaluator;

    @Mock
    private Discriminator<String> discriminator;

    @Mock
    private CyclicBufferTracker<String> cbTracker;

    @Mock
    private CyclicBuffer<String> buffer;

    @Mock
    private Context context;

    @Mock
    private ExecutorService executorService;

    // result of async submit (not used in sync test)
    @Mock
    private Future<?> future;

    // -------------------------------------------------------------------------
    private static class TestSMTPAppender<E> extends SMTPAppenderBase<E> {

        @Override
        protected boolean eventMarksEndOfLife(E eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<E> cb, StringBuffer sbuf) {
            // no‑op for the test
        }

        @Override
        protected PatternLayoutBase<E> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<E> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<E> cb, E eventObject) {
            // no‑op – the test will spy on this method
        }

        @Override
        protected void updateMimeMsg(MimeMessage mimeMsg, CyclicBuffer<E> cb, E lastEventObject) {
            // no‑op – not needed for the current tests
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a spy so we can verify protected method invocations
        appender = spy(new TestSMTPAppender<>());
        // Wire the mocked collaborators into the appender
        appender.setContext(context);
        appender.setEvaluator(evaluator);
        appender.setDiscriminator(discriminator);
        appender.setCyclicBufferTracker(cbTracker);
        // we test the synchronous path
        appender.setAsynchronousSending(false);
        // Context must provide an ExecutorService – required even when async is off
        when(context.getExecutorService()).thenReturn(executorService);
        // generic‑type‑safe stubbing of submit(...)
        Mockito.<Future<?>>when(executorService.submit(any(Runnable.class))).thenReturn(future);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy between tests to avoid cross‑test interference
        reset(appender);
    }

    /**
     * Sets a private field via reflection.
     */
    private static void setField(Object target, String name, Object value) {
        try {
            var f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Reads a private field via reflection.
     */
    private static Object getField(Object target, String name) {
        try {
            var f = target.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

//     @Test
//     void whenCheckEntryConditionsIsFalse_thenAppendReturnsEarly() {
//         // GIVEN
//         String event = "dummy-event";
//         doReturn(false).when(appender).checkEntryConditions();
//         // WHEN
//         appender.append(event);
//         // THEN – nothing else should happen
//         verify(appender, never()).subAppend(any(), any());
//         verify(discriminator, never()).getDiscriminatingValue(any());
//         verify(cbTracker, never()).getOrCreate(any(), anyLong());
//         verify(evaluator, never()).evaluate(any());
//         verify(appender, never()).sendBuffer(any(), any());
//     }

//     @Test
//     void whenEvaluatorReturnsFalse_thenNoSendingOccurs() {
//         // GIVEN
//         String event = "event-no-send";
//         String key = "key1";
//         doReturn(true).when(appender).checkEntryConditions();
//         when(discriminator.getDiscriminatingValue(event)).thenReturn(key);
//         when(cbTracker.getOrCreate(eq(key), anyLong())).thenReturn(buffer);
//         // evaluator says “do not send”
//         when(evaluator.evaluate(event)).thenReturn(false);
//         // WHEN
//         appender.append(event);
//         // THEN
//         // subAppend must be called (the appender always adds the event to the buffer)
//         verify(appender, times(1)).subAppend(buffer, event);
//         // No sending related calls
//         verify(appender, never()).sendBuffer(any(), any());
//     }

    @Test
    void whenEvaluatorTrueAndAsyncDisabled_thenSendBufferIsInvoked() throws Exception {
        // GIVEN
        String event = "event-send-sync";
        String key = "sync-key";
        doReturn(true).when(appender).checkEntryConditions();
        when(discriminator.getDiscriminatingValue(event)).thenReturn(key);
        when(cbTracker.getOrCreate(eq(key), anyLong())).thenReturn(buffer);
        // trigger sending
        when(evaluator.evaluate(event)).thenReturn(true);
        // Stub out the protected sendBuffer method – we only want to verify that it is called
        doNothing().when(appender).sendBuffer(any(CyclicBuffer.class), eq(event));
        // WHEN
        appender.append(event);
        // THEN
        // subAppend must have been called first
        verify(appender, times(1)).subAppend(buffer, event);
        // Then sendBuffer must be called with a *clone* of the original buffer.
        // We cannot directly compare the clone, but we can verify that the method was invoked.
        verify(appender, times(1)).sendBuffer(any(CyclicBuffer.class), eq(event));
        // Asynchronous flag is false, therefore the executor must NOT be used.
        verify(executorService, never()).submit(any(Runnable.class));
    }

    @Test
    void whenEvaluatorTrueAndAsyncEnabled_thenSubmitIsUsed() throws Exception {
        // GIVEN
        String event = "event-send-async";
        String key = "async-key";
        // enable async for this test
        appender.setAsynchronousSending(true);
        doReturn(true).when(appender).checkEntryConditions();
        when(discriminator.getDiscriminatingValue(event)).thenReturn(key);
        when(cbTracker.getOrCreate(eq(key), anyLong())).thenReturn(buffer);
        // trigger sending
        when(evaluator.evaluate(event)).thenReturn(true);
        // WHEN
        appender.append(event);
        // THEN
        verify(appender, times(1)).subAppend(buffer, event);
        // In async mode the protected sendBuffer method must NOT be called directly
        verify(appender, never()).sendBuffer(any(CyclicBuffer.class), any());
        // Instead the executor service should receive a Runnable
        verify(executorService, times(1)).submit(any(Runnable.class));
    }

//     @Test
//     void whenEventMarksEndOfLife_thenTrackerEndsComponent() {
//         // GIVEN
//         String event = "event-end-of-life";
//         String key = "eol-key";
//         // Make the concrete appender think the event ends life
//         doReturn(true).when(appender).checkEntryConditions();
//         doReturn(true).when(appender).eventMarksEndOfLife(event);
//         when(discriminator.getDiscriminatingValue(event)).thenReturn(key);
//         when(cbTracker.getOrCreate(eq(key), anyLong())).thenReturn(buffer);
//         // sending not relevant
//         when(evaluator.evaluate(event)).thenReturn(false);
//         // WHEN
//         appender.append(event);
//         // THEN
//         verify(cbTracker, times(1)).endOfLife(key);
//     }

//     @Test
//     void statusMessageIsPrintedPeriodically() {
//         // GIVEN
//         String event = "event-status";
//         String key = "status-key";
//         // Force the internal timing fields so that a status message will be printed
//         appender.lastTrackerStatusPrint = 0L;
//         // very small delay
//         appender.delayBetweenStatusMessages = 1L;
//         doReturn(true).when(appender).checkEntryConditions();
//         when(discriminator.getDiscriminatingValue(event)).thenReturn(key);
//         when(cbTracker.getOrCreate(eq(key), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenReturn(false);
//         when(cbTracker.getComponentCount()).thenReturn(42);
//         // Capture the info message via a spy on the appender's addInfo method
//         doNothing().when(appender).addInfo(anyString());
//         // WHEN
//         appender.append(event);
//         // THEN – addInfo should have been called once with a message containing the component count
//         verify(appender, times(1)).addInfo(contains("42"));
//     }

    @Test
    void whenEvaluationException_thenErrorCountIncrementedAndAddErrorCalled() throws Exception {
        String event = "eventEvalException";
        doReturn(true).when(appender).checkEntryConditions();
        when(discriminator.getDiscriminatingValue(event)).thenReturn("key");
        when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
        when(evaluator.evaluate(event)).thenThrow(new EvaluationException("boom"));
        // spy on addError to verify logging
        doNothing().when(appender).addError(anyString(), any(Throwable.class));
        // initial errorCount should be 0
        assertEquals(0, (int) getField(appender, "errorCount"));
        appender.append(event);
        // errorCount must be incremented
        assertEquals(1, (int) getField(appender, "errorCount"));
        verify(appender, times(1)).addError(contains("SMTPAppender's EventEvaluator threw an Exception-"), any(EvaluationException.class));
        // no sendBuffer should be called
        verify(appender, never()).sendBuffer(any(), any());
    }

//     @Test
//     void whenEventEvaluatorThrowsRuntimeException_thenExceptionPropagates() {
//         String event = "eventEvalRuntime";
//         doReturn(true).when(appender).checkEntryConditions();
//         when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
//         when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenThrow(new RuntimeException("runtime"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append(event));
//         assertEquals("runtime", ex.getMessage());
//     }

    @Test
    void whenDiscriminatorIsNull_thenNPE() {
        String event = "sampleEvent";
        appender.setDiscriminator(null);
        doReturn(true).when(appender).checkEntryConditions();
        NullPointerException ex = assertThrows(NullPointerException.class, () -> appender.append(event));
        // message is not guaranteed – just ensure NPE occurs
        assertNotNull(ex);
    }

    @Test
    void whenCyclicBufferTrackerIsNull_thenNPE() {
        String event = "sampleEvent";
        appender.setCyclicBufferTracker(null);
        doReturn(true).when(appender).checkEntryConditions();
        when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
        NullPointerException ex = assertThrows(NullPointerException.class, () -> appender.append(event));
        assertNotNull(ex);
    }

    @Test
    void whenEventEvaluatorIsNull_thenNPE() {
        String event = "sampleEvent";
        appender.setEvaluator(null);
        doReturn(true).when(appender).checkEntryConditions();
        when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
        when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> appender.append(event));
        assertNotNull(ex);
    }

//     @Test
//     void whenExecutorRejectsTask_thenRejectedExecutionExceptionPropagates() {
//         String event = "eventAsyncReject";
//         appender.setAsynchronousSending(true);
//         doReturn(true).when(appender).checkEntryConditions();
//         when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
//         when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenReturn(true);
//         when(executorService.submit(any(Runnable.class))).thenThrow(new RejectedExecutionException("rejected"));
//         assertThrows(RejectedExecutionException.class, () -> appender.append(event));
//     }

    @Test
    void whenSendBufferThrowsMessagingException_thenPropagates() throws Exception {
        String event = "eventSyncSendException";
        appender.setAsynchronousSending(false);
        doReturn(true).when(appender).checkEntryConditions();
        when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
        when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
        when(evaluator.evaluate(event)).thenReturn(true);
        doThrow(new MessagingException("mail error")).when(appender).sendBuffer(any(CyclicBuffer.class), eq(event));
        MessagingException ex = assertThrows(MessagingException.class, () -> appender.append(event));
        assertEquals("mail error", ex.getMessage());
    }

//     @Test
//     void whenEventMarksEndOfLifeThrowsRuntimeException_thenPropagates() {
//         String event = "eventEndOfLifeException";
//         doReturn(true).when(appender).checkEntryConditions();
//         doThrow(new RuntimeException("boom")).when(appender).eventMarksEndOfLife(event);
//         when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
//         when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenReturn(false);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append(event));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void whenCbTrackerEndOfLifeThrowsRuntimeException_thenPropagates() {
//         String event = "eventEndOfLifeTrigger";
//         doReturn(true).when(appender).checkEntryConditions();
//         doReturn(true).when(appender).eventMarksEndOfLife(event);
//         when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
//         when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenReturn(false);
//         doThrow(new RuntimeException("tracker boom")).when(cbTracker).endOfLife("k");
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append(event));
//         assertEquals("tracker boom", ex.getMessage());
//     }

//     @Test
//     void whenRemoveStaleComponentsThrowsRuntimeException_thenPropagates() {
//         String event = "eventNormal";
//         doReturn(true).when(appender).checkEntryConditions();
//         when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
//         when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenReturn(false);
//         doThrow(new RuntimeException("remove boom")).when(cbTracker).removeStaleComponents(anyLong());
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> appender.append(event));
//         assertEquals("remove boom", ex.getMessage());
//     }

//     @Test
//     void statusPrintDelayMultiplicationFalse_whenDelayAtMaximum() {
//         String event = "eventStatusPrintMaxed";
//         // Set delay to the maximum constant (use reflection to read the constant)
//         long maxDelay = (long) getField(SMTPAppenderBase.class, "MAX_DELAY_BETWEEN_STATUS_MESSAGES");
//         appender.lastTrackerStatusPrint = 0L;
//         // already at max
//         appender.delayBetweenStatusMessages = maxDelay;
//         doReturn(true).when(appender).checkEntryConditions();
//         when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
//         when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenReturn(false);
//         when(cbTracker.getComponentCount()).thenReturn(7);
//         doNothing().when(appender).addInfo(anyString());
//         appender.append(event);
//         verify(appender, times(1)).addInfo(contains("7"));
//         // delay must stay unchanged
//         assertEquals(maxDelay, appender.delayBetweenStatusMessages);
//     }

//     @Test
//     void statusPrintNotTriggered_whenDelayNotElapsed() {
//         String event = "eventNoStatusPrint";
//         // Simulate that the last print was just now and delay is huge
//         appender.lastTrackerStatusPrint = System.currentTimeMillis();
//         // 10 seconds
//         appender.delayBetweenStatusMessages = 10_000L;
//         doReturn(true).when(appender).checkEntryConditions();
//         when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
//         when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenReturn(false);
//         doNothing().when(appender).addInfo(anyString());
//         appender.append(event);
//         verify(appender, never()).addInfo(anyString());
//     }

//     @Test
//     void asynchronousSendingFutureIsSetAfterAsyncSubmit() {
//         String event = "eventAsyncFuture";
//         appender.setAsynchronousSending(true);
//         doReturn(true).when(appender).checkEntryConditions();
//         when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
//         when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenReturn(true);
//         Mockito.<Future<?>>when(executorService.submit(any(Runnable.class))).thenReturn(future);
//         appender.append(event);
//         // The future should be stored inside the appender
//         Object storedFuture = getField(appender, "asynchronousSendingFuture");
//         assertSame(future, storedFuture);
//     }

    @Test
    void originalBufferClearedAfterSynchronousSend() throws Exception {
        String event = "eventTriggerSyncSend";
        appender.setAsynchronousSending(false);
        doReturn(true).when(appender).checkEntryConditions();
        when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
        // Use a real CyclicBuffer to be able to verify clear()
        CyclicBuffer<String> realBuffer = new CyclicBuffer<>(10);
        when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(realBuffer);
        when(evaluator.evaluate(event)).thenReturn(true);
        doNothing().when(appender).sendBuffer(any(CyclicBuffer.class), eq(event));
        appender.append(event);
        // After cloning, the original buffer must be cleared
        assertEquals(0, realBuffer.length());
        // Verify that sendBuffer received a buffer (the clone) – its length is irrelevant for this test
        verify(appender, times(1)).sendBuffer(any(CyclicBuffer.class), eq(event));
    }

    @Test
    void multipleEventsShareSameKey_BufferAccumulatesAndIsSentOnSecondEvent() throws Exception {
        String key = "SAME_KEY";
        String firstEvent = "firstEvent";
        String secondEvent = "secondEventTrigger";
        // First call – evaluator false, buffer should just receive the event
        doReturn(true).when(appender).checkEntryConditions();
        when(discriminator.getDiscriminatingValue(firstEvent)).thenReturn(key);
        CyclicBuffer<String> sharedBuffer = new CyclicBuffer<>(10);
        when(cbTracker.getOrCreate(eq(key), anyLong())).thenReturn(sharedBuffer);
        when(evaluator.evaluate(firstEvent)).thenReturn(false);
        appender.append(firstEvent);
        assertEquals(1, sharedBuffer.length());
        // Second call – evaluator true, buffer should be cloned, cleared and sent
        // clear previous interactions
        reset(appender);
        doReturn(true).when(appender).checkEntryConditions();
        when(discriminator.getDiscriminatingValue(secondEvent)).thenReturn(key);
        when(cbTracker.getOrCreate(eq(key), anyLong())).thenReturn(sharedBuffer);
        when(evaluator.evaluate(secondEvent)).thenReturn(true);
        doNothing().when(appender).sendBuffer(any(CyclicBuffer.class), eq(secondEvent));
        appender.append(secondEvent);
        // After the second append the original buffer must be empty
        assertEquals(0, sharedBuffer.length());
        // Verify that sendBuffer was called with a clone (different instance)
        verify(appender, times(1)).sendBuffer(argThat(buf -> buf != sharedBuffer), eq(secondEvent));
    }

//     @Test
//     void eventMarksEndOfLifeFalse_BufferRetained() {
//         String event = "eventEndOfLifeFalse";
//         String key = "eol-false-key";
//         doReturn(true).when(appender).checkEntryConditions();
//         doReturn(false).when(appender).eventMarksEndOfLife(event);
//         when(discriminator.getDiscriminatingValue(event)).thenReturn(key);
//         when(cbTracker.getOrCreate(eq(key), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenReturn(false);
//         appender.append(event);
//         verify(cbTracker, never()).endOfLife(anyString());
//         // ensure removeStaleComponents is still called (no exception)
//         verify(cbTracker, times(1)).removeStaleComponents(anyLong());
//     }

//     @Test
//     void discriminatorReturnsNullKey_BufferHandledGracefully() {
//         String event = "eventWithNullDiscriminator";
//         doReturn(true).when(appender).checkEntryConditions();
//         when(discriminator.getDiscriminatingValue(event)).thenReturn(null);
//         // The tracker should be called with a null key; we let it return a mock buffer
//         when(cbTracker.getOrCreate(isNull(), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenReturn(false);
//         appender.append(event);
//         verify(cbTracker, times(1)).getOrCreate(isNull(), anyLong());
//         verify(appender, times(1)).subAppend(buffer, event);
//     }

//     @Test
//     void whenEventEvaluatorThrowsEvaluationException_errorCountIncrementsButNoSend() {
//         String event = "eventEvalException2";
//         doReturn(true).when(appender).checkEntryConditions();
//         when(discriminator.getDiscriminatingValue(event)).thenReturn("k");
//         when(cbTracker.getOrCreate(anyString(), anyLong())).thenReturn(buffer);
//         when(evaluator.evaluate(event)).thenThrow(new EvaluationException("eval ex"));
//         doNothing().when(appender).addError(anyString(), any(Throwable.class));
//         int before = (int) getField(appender, "errorCount");
//         appender.append(event);
//         int after = (int) getField(appender, "errorCount");
//         assertEquals(before + 1, after);
//         verify(appender, never()).sendBuffer(any(), any());
//     }
}