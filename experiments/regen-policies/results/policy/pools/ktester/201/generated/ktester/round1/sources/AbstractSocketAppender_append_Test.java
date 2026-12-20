package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.concurrent.BlockingDeque;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.Duration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class AbstractSocketAppender_append_Test {

    @Mock
    private BlockingDeque<String> mockDeque;

    private TestSocketAppender appender;

    /**
     * a concrete subclass that lets us instantiate the abstract class
     */
    private static class TestSocketAppender extends AbstractSocketAppender<String> {

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // not needed for the append tests
            return null;
        }

        @Override
        protected void postProcessEvent(String event) {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh appender for each test and inject the mocked deque
        appender = spy(new TestSocketAppender());
        // The deque field is private; use reflection to set it.
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, mockDeque);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference
        Mockito.reset(mockDeque);
    }

    private static Stream<Arguments> provideTimeoutScenarios() {
        return Stream.of(// positive timeout (7 seconds)
        Arguments.of("msg7", new Duration(7_000L), 7_000L), // zero timeout – non‑blocking offer
        Arguments.of("msg0", new Duration(0L), 0L), // negative timeout – treated as immediate timeout by BlockingDeque
        Arguments.of("msgNeg", new Duration(-10L), -10L));
    }

    @Test
    void shouldNotAppendWhenEventIsNullOrAppenderNotStarted() throws Exception {
        // Appender is *not* started – the started flag is false by default.
        // 1) null event
        appender.append(null);
        verifyNoInteractions(mockDeque);
        // 2) non‑null event while not started
        appender.append("some-event");
        verifyNoInteractions(mockDeque);
    }

    @Test
    void shouldOfferEventWhenStartedAndQueueAcceptsIt() throws Exception {
        // Arrange: start the appender (sets the internal started flag)
        appender.start();
        // The start() implementation may re‑initialise the deque, so re‑inject the mock.
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, mockDeque);
        when(mockDeque.offer(eq("msg"), anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(true);
        // Act
        appender.append("msg");
        // Assert
        verify(mockDeque, times(1)).offer(eq("msg"), anyLong(), eq(TimeUnit.MILLISECONDS));
        // No informational message should be logged
        verify(appender, never()).addInfo(anyString());
    }

    @Test
    void shouldLogInfoWhenOfferTimesOut() throws Exception {
        // Arrange
        appender.start();
        // Re‑inject the mock after start()
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, mockDeque);
        when(mockDeque.offer(eq("msg"), anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(false);
        // Act
        appender.append("msg");
        // Assert
        verify(mockDeque, times(1)).offer(eq("msg"), anyLong(), eq(TimeUnit.MILLISECONDS));
        verify(appender, times(1)).addInfo(contains("Dropping event due to timeout limit"));
    }

    @Test
    void shouldLogErrorWhenInterruptedDuringOffer() throws Exception {
        // Arrange
        appender.start();
        // Re‑inject the mock after start()
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, mockDeque);
        InterruptedException ie = new InterruptedException("interrupted for test");
        when(mockDeque.offer(eq("msg"), anyLong(), eq(TimeUnit.MILLISECONDS))).thenThrow(ie);
        // Act
        appender.append("msg");
        // Assert: addError must be called with the expected message and the original exception
        verify(appender, times(1)).addError(contains("Interrupted while appending event to SocketAppender"), eq(ie));
        // No info should be logged
        verify(appender, never()).addInfo(anyString());
    }

    /**
     * Parameterised test that verifies the {@code eventDelayLimit} is correctly
     * forwarded to {@link BlockingDeque#offer(Object,long,java.util.concurrent.TimeUnit)}.
     */
    @ParameterizedTest(name = "[{index}] delay={1}ms")
    @MethodSource("provideTimeoutScenarios")
    void shouldUseConfiguredEventDelayLimit(String event, Duration delay, long expectedMs) throws Exception {
        // Configure the delay before starting the appender
        appender.setEventDelayLimit(delay);
        appender.start();
        // Re‑inject the mock after start()
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, mockDeque);
        when(mockDeque.offer(eq(event), anyLong(), eq(TimeUnit.MILLISECONDS))).thenReturn(true);
        // Act
        appender.append(event);
        // Capture the timeout argument passed to offer()
        ArgumentCaptor<Long> timeoutCaptor = ArgumentCaptor.forClass(Long.class);
        verify(mockDeque).offer(eq(event), timeoutCaptor.capture(), eq(TimeUnit.MILLISECONDS));
        assertEquals(expectedMs, timeoutCaptor.getValue(), "The timeout passed to offer() must match the configured Duration");
        // No logging expected for a successful enqueue
        verify(appender, never()).addInfo(anyString());
        verify(appender, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void shouldThrowNullPointerExceptionWhenDequeIsNull() throws Exception {
        // Arrange: start the appender so that isStarted() returns true
        appender.start();
        // After start(), replace the deque with null via reflection
        Field dequeField = AbstractSocketAppender.class.getDeclaredField("deque");
        dequeField.setAccessible(true);
        dequeField.set(appender, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> appender.append("msg"));
    }
}
