package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_append_Test {

    /**
     * The appender instance under test.
     */
    private TestAppender appender;

    /**
     * Mocked queue used to verify that {@code offer} is called correctly.
     */
    @Mock
    private BlockingDeque<String> mockDeque;

    /**
     * Concrete implementation used only for testing.
     */
    private static class TestAppender extends AbstractSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not needed for the append tests
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // No post‑processing required for the tests
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        appender = new TestAppender();
        // The appender must be started so that isStarted() returns true.
        // AppenderBase.start() sets the internal started flag.
        appender.start();
        // Replace the internally created queue with our mock.
        injectDeque(appender, mockDeque);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Helper that injects a mock {@code BlockingDeque} into the private
     * {@code deque} field of {@link AbstractSocketAppender}.
     */
    private static void injectDeque(AbstractSocketAppender<?> appender, BlockingDeque<?> deque) throws Exception {
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, deque);
    }

    private static Stream<Arguments> earlyReturnProvider() {
        return Stream.of(// event is null, appender is started
        Arguments.of(null, true), // event is non‑null, appender not started
        Arguments.of("someEvent", false));
    }

    @Test
    void shouldNotAppendWhenEventIsNull() {
        // Given an appender that is started (handled in @BeforeEach)
        // When a null event is appended
        appender.append(null);
        // Then the underlying queue must never be touched.
        verifyNoInteractions(mockDeque);
    }

    @Test
    void shouldNotAppendWhenAppenderNotStarted() {
        // Given an appender that has been stopped
        appender.stop();
        // When a non‑null event is appended
        appender.append("some-event");
        // Then the queue must not be used because the appender is not started.
        verifyNoInteractions(mockDeque);
    }

    @Test
    void shouldOfferEventToQueueWhenStarted() throws Exception {
        // Given a started appender with a mock queue
        when(mockDeque.offer(eq("test-event"), anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(true);
        // When the event is appended
        appender.append("test-event");
        // Then the queue's offer method must be called with the correct arguments.
        verify(mockDeque, times(1)).offer(eq("test-event"), anyLong(), eq(TimeUnit.MILLISECONDS));
    }

    @Test
    void shouldLogInfoWhenQueueOfferTimesOut() throws Exception {
        // Given a started appender whose queue returns false (timeout)
        when(mockDeque.offer(anyString(), anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(false);
        // Spy on the appender to verify that addInfo is invoked.
        TestAppender spyAppender = spy(appender);
        // Re‑inject the same mock queue into the spy (the field is still private).
        injectDeque(spyAppender, mockDeque);
        // When the event is appended
        spyAppender.append("slow-event");
        // Then addInfo must be called (the exact message is not asserted here).
        verify(spyAppender, times(1)).addInfo(contains("Dropping event due to timeout limit"));
    }

    @Test
    void shouldLogErrorWhenInterruptedDuringOffer() throws Exception {
        // Given a queue that throws InterruptedException
        when(mockDeque.offer(anyString(), anyLong(), eq(TimeUnit.MILLISECONDS))).thenThrow(new InterruptedException("interrupted"));
        // Spy on the appender to verify that addError is invoked.
        TestAppender spyAppender = spy(appender);
        injectDeque(spyAppender, mockDeque);
        // When the event is appended
        spyAppender.append("event");
        // Then addError must be called with the thrown exception.
        verify(spyAppender, times(1)).addError(eq("Interrupted while appending event to SocketAppender"), any(InterruptedException.class));
    }

    /**
     * Parameterized test covering the two early‑return branches:
     * <ul>
     *   <li>event == null (appender started)</li>
     *   <li>appender not started (event non‑null)</li>
     * </ul>
     * In both cases the method must return without touching the deque
     * and without logging any info or error messages.
     */
    @ParameterizedTest(name = "{index} => event={0}, started={1}")
    @MethodSource("earlyReturnProvider")
    void shouldReturnEarlyWithoutInteraction(String event, boolean started) throws Exception {
        // Arrange: adjust the started state as required.
        if (!started) {
            appender.stop();
        }
        // Use a spy to verify that no logging methods are invoked.
        TestAppender spyAppender = spy(appender);
        // keep the mock in place
        injectDeque(spyAppender, mockDeque);
        // Act
        spyAppender.append(event);
        // Assert: no interaction with the queue and no logging.
        verifyNoInteractions(mockDeque);
        verify(spyAppender, never()).addInfo(anyString());
        verify(spyAppender, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void shouldThrowNullPointerExceptionWhenDequeIsNull() {
        // Arrange: remove the deque (set it to null) after the appender has been started.
        assertDoesNotThrow(() -> injectDeque(appender, null));
        // Act & Assert: calling append should propagate NPE.
        assertThrows(NullPointerException.class, () -> appender.append("testEvent"));
    }
}
