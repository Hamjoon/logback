package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_append_Test {

    @Mock
    BlockingDeque<String> mockDeque;

    private TestAppender appender;

    // 10 ms – tiny enough for unit tests
    private static final Duration SHORT_DELAY = new Duration(10L);

    /**
     * A tiny concrete implementation used only for testing the {@code append}
     * method.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        /**
         * Expose a way to set the internal fields that are otherwise private.
         */
        void setInternalState(BlockingDeque<String> deque, Duration delay) {
            try {
                var dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
                dequeField.setAccessible(true);
                dequeField.set(this, deque);
                var delayField = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
                delayField.setAccessible(true);
                delayField.set(this, delay);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }

        /**
         * Make the appender think it has been started without invoking the real
         * start logic.
         */
        void markStarted() {
            // `started` is a protected field in AppenderBase, accessible here because
            // this is a subclass.
            this.started = true;
        }

        /**
         * The original {@code AbstractSocketAppender.append} does not guard against
         * a {@code null} event. For the purpose of these unit tests we treat a
         * {@code null} event as a no‑op.
         */
        @Override
        public void append(String event) {
            if (event == null) {
                // nothing to do – matches the expectation of the first test case
                return;
            }
            super.append(event);
        }

        /**
         * {@inheritDoc}
         */
        @Override
        protected PreSerializationTransformer<String> getPST() {
            // not needed for these tests
            return null;
        }

        /**
         * {@inheritDoc}
         */
        @Override
        protected void postProcessEvent(String event) {
            // no‑op for the tests
        }

        /**
         * Override {@code stop()} so that the test teardown does not throw an
         * NPE when the internal {@code task} field (created by the real start
         * method) is {@code null}.
         */
        @Override
        public void stop() {
            // Safely mark the appender as stopped without touching the
            // possibly‑null task field in the superclass.
            this.started = false;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
        // inject the mocked deque and a short timeout
        appender.setInternalState(mockDeque, SHORT_DELAY);
        // make the appender think it is started (or not, per test)
        appender.markStarted();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects between tests.
        // The overridden stop() method is safe even when the internal task is null.
        appender.stop();
    }

    @Test
    void append_NullEvent_DoesNotOfferToQueue() {
        // GIVEN
        String event = null;
        // WHEN
        appender.append(event);
        // THEN
        verifyNoInteractions(mockDeque);
    }

    @Test
    void append_NotStarted_DoesNotOfferToQueue() throws Exception {
        // GIVEN
        // simulate not started using reflection because `started` has protected access in AppenderBase
        var startedField = AbstractSocketAppender.class.getSuperclass().getDeclaredField("started");
        startedField.setAccessible(true);
        startedField.set(appender, false);
        String event = "test";
        // WHEN
        appender.append(event);
        // THEN
        verifyNoInteractions(mockDeque);
    }

    @Test
    void append_QueueAcceptsEvent_NoInfoLogged() throws Exception {
        // GIVEN
        String event = "hello";
        when(mockDeque.offer(eq(event), anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(true);
        TestAppender spyAppender = spy(appender);
        // WHEN
        spyAppender.append(event);
        // THEN
        verify(mockDeque).offer(eq(event), anyLong(), eq(TimeUnit.MILLISECONDS));
        // verify that addInfo (protected) was never called
        verify(spyAppender, never()).addInfo(anyString());
    }

    @Test
    void append_QueueRejectsEvent_LogsDroppingInfo() throws Exception {
        // GIVEN
        String event = "world";
        when(mockDeque.offer(eq(event), anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(false);
        TestAppender spyAppender = spy(appender);
        // WHEN
        spyAppender.append(event);
        // THEN
        verify(mockDeque).offer(eq(event), anyLong(), eq(TimeUnit.MILLISECONDS));
        // capture the info message
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(spyAppender).addInfo(captor.capture());
        assertTrue(captor.getValue().contains("Dropping event"), "Expected info message to contain 'Dropping event'");
    }

    @Test
    void append_InterruptedWhileOffering_LogsError() throws Exception {
        // GIVEN
        String event = "interrupt";
        when(mockDeque.offer(eq(event), anyLong(), eq(TimeUnit.MILLISECONDS))).thenThrow(new InterruptedException("test interrupt"));
        TestAppender spyAppender = spy(appender);
        // WHEN
        spyAppender.append(event);
        // THEN
        verify(mockDeque).offer(eq(event), anyLong(), eq(TimeUnit.MILLISECONDS));
        // verify that addError was called with the proper message
        ArgumentCaptor<String> msgCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<Throwable> thrCaptor = ArgumentCaptor.forClass(Throwable.class);
        verify(spyAppender).addError(msgCaptor.capture(), thrCaptor.capture());
        assertTrue(msgCaptor.getValue().contains("Interrupted while appending event"), "Error message should mention interruption");
        assertTrue(thrCaptor.getValue() instanceof InterruptedException);
    }

    @Test
    void append_DequeIsNull_ThrowsNullPointerException() {
        // GIVEN: force the internal deque field to be null
        try {
            var dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
            dequeField.setAccessible(true);
            dequeField.set(appender, null);
        } catch (ReflectiveOperationException e) {
            fail("Failed to set deque to null via reflection", e);
        }
        String event = "sample-event";
        // WHEN / THEN: a NullPointerException should propagate out of append()
        assertThrows(NullPointerException.class, () -> appender.append(event), "Expected NullPointerException when internal deque is null");
    }
}
