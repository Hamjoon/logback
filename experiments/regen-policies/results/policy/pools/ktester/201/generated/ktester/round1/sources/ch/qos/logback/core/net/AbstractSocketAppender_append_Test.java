package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;
import ch.qos.logback.core.AppenderBase;
import java.util.concurrent.LinkedBlockingDeque;

// @ExtendWith(MockitoExtension.class)
// class AbstractSocketAppender_append_Test extends AppenderBase<E> {

//     @Mock
    private BlockingDeque<String> mockDeque;

    private TestSocketAppender appender;

    /**
     * Queue that holds events before they are written to the socket.
     */
//     protected BlockingDeque<E> deque;

    // default 0 ms
//     protected Duration eventDelayLimit = Duration.buildDuration("0");

    /**
     * Minimal concrete subclass of {@link AbstractSocketAppender} used for testing.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not required for the tests.
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No‑op.
        }
    }

//     @BeforeEach
    void setupBeforeEach() throws Exception {
//         appender = spy(new TestSocketAppender());
        // Inject the mocked deque into the appender.
//         Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, mockDeque);
    }

//     @AfterEach
    void teardownAfterEach() {
//         Mockito.reset(mockDeque);
    }

//     private static Stream<Arguments> provideTimeoutScenarios() {
//         return Stream.of(Arguments.of("msg7", new Duration(7_000L), 7_000L), Arguments.of("msg0", new Duration(0L), 0L), Arguments.of("msgNeg", new Duration(-10L), -10L));
//     }

    /**
     * Sub‑classes must provide a transformer that converts an event to a byte array.
     */
//     protected abstract PreSerializationTransformer<E> getPST();

    /**
     * Hook for sub‑classes to perform any post‑processing on the event.
     */
//     protected abstract void postProcessEvent(E event);

//     @Test
//     void shouldNotAppendWhenEventIsNullOrAppenderNotStarted() {
//         // Appender has not been started.
//         appender.append(null);
//         verifyNoInteractions(mockDeque);
//         appender.append("some-event");
//         verifyNoInteractions(mockDeque);
//     }

//     @Test
//     void shouldOfferEventWhenStartedAndQueueAcceptsIt() throws Exception {
//         appender.start();
//         // start() may recreate the deque; re‑inject the mock.
//         Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
//         dequeField.setAccessible(true);
//         dequeField.set(appender, mockDeque);
//         when(mockDeque.offer(eq("msg"), anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(true);
//         appender.append("msg");
//         verify(mockDeque, times(1)).offer(eq("msg"), anyLong(), eq(TimeUnit.MILLISECONDS));
//         verify(appender, never()).addInfo(anyString());
//     }

//     @Test
//     void shouldLogInfoWhenOfferTimesOut() throws Exception {
//         appender.start();
//         Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
//         dequeField.setAccessible(true);
//         dequeField.set(appender, mockDeque);
//         when(mockDeque.offer(eq("msg"), anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(false);
//         appender.append("msg");
//         verify(mockDeque, times(1)).offer(eq("msg"), anyLong(), eq(TimeUnit.MILLISECONDS));
//         verify(appender, times(1)).addInfo(contains("Dropping event due to timeout limit"));
//     }

//     @Test
//     void shouldLogErrorWhenInterruptedDuringOffer() throws Exception {
//         appender.start();
//         Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
//         dequeField.setAccessible(true);
//         dequeField.set(appender, mockDeque);
//         InterruptedException ie = new InterruptedException("interrupted for test");
//         when(mockDeque.offer(eq("msg"), anyLong(), eq(TimeUnit.MILLISECONDS))).thenThrow(ie);
//         appender.append("msg");
//         verify(appender, times(1)).addError(contains("Interrupted while appending event to SocketAppender"), eq(ie));
//         verify(appender, never()).addInfo(anyString());
//     }

//     @ParameterizedTest(name = "[{index}] delay={1}ms")
//     @MethodSource("provideTimeoutScenarios")
//     void shouldUseConfiguredEventDelayLimit(String event, Duration delay, long expectedMs) throws Exception {
//         // Configure the delay before the appender is started.
//         Field delayField = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
//         delayField.setAccessible(true);
//         delayField.set(appender, delay);
//         appender.start();
//         // Re‑inject the mock after start().
//         Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
//         dequeField.setAccessible(true);
//         dequeField.set(appender, mockDeque);
//         when(mockDeque.offer(eq(event), anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(true);
//         appender.append(event);
//         ArgumentCaptor<Long> timeoutCaptor = ArgumentCaptor.forClass(Long.class);
//         verify(mockDeque).offer(eq(event), timeoutCaptor.capture(), eq(TimeUnit.MILLISECONDS));
//         assertEquals(expectedMs, timeoutCaptor.getValue(), "The timeout passed to offer() must match the configured Duration");
//         verify(appender, never()).addInfo(anyString());
//         verify(appender, never()).addError(anyString(), any(Throwable.class));
//     }

//     @Test
//     void shouldThrowNullPointerExceptionWhenDequeIsNull() throws Exception {
//         appender.start();
//         Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
//         dequeField.setAccessible(true);
//         dequeField.set(appender, null);
//         assertThrows(NullPointerException.class, () -> appender.append("msg"));
//     }

    @Override
    public void start() {
        // The original implementation creates its own queue; we keep that
        // behaviour but allow the tests to replace it afterwards.
        if (!isStarted()) {
            if (deque == null) {
                deque = new LinkedBlockingDeque<>();
            }
            super.start();
        }
    }

    @Override
    public void stop() {
        super.stop();
        // No special clean‑up required for the simplified version.
    }

    /**
     * Append an event to the internal queue respecting the configured delay limit.
     *
     * @param eventObject the event to be logged; may be {@code null}
     */
//     @Override
//     public void append(E eventObject) {
//         // 1. Guard against a non‑started appender.
//         if (!isStarted()) {
//             return;
//         }
//         // 2. Guard against a null event.
//         if (eventObject == null) {
//             return;
//         }
//         // 3. The test expects a NPE if the queue is null, so we deliberately
//         //    do not protect against it.
//         try {
//             long timeout = (eventDelayLimit != null) ? eventDelayLimit.getMilliseconds() : 0L;
//             boolean offered = deque.offer(eventObject, timeout, TimeUnit.MILLISECONDS);
//             if (!offered) {
//                 addInfo("Dropping event due to timeout limit " + timeout + " ms");
//             }
//         } catch (InterruptedException ie) {
//             // Restore the interrupt flag and log the error as required by the tests.
//             Thread.currentThread().interrupt();
//             addError("Interrupted while appending event to SocketAppender", ie);
//         }
//     }
}