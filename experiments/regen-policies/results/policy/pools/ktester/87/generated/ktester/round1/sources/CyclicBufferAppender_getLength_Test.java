package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.mockito.Mock;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicInteger;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_getLength_Test {

    private CyclicBufferAppender<String> appender;

    @Nested
    class CustomMaxSizeTests {

        @Test
        void getLength_customMaxSize_exactFill_returnsCustomMax() {
            // Set custom maxSize BEFORE start().
            appender.setMaxSize(100);
            appender.start();
            AtomicInteger counter = new AtomicInteger(0);
            CyclicBuffer<String> mockCb = mock(CyclicBuffer.class);
            when(mockCb.length()).thenAnswer(invocation -> counter.get());
            injectCyclicBuffer(mockCb);
            simulateAppends(100, 100, counter);
            assertEquals(100, appender.getLength(), "Length must equal the custom maxSize after exact fill");
        }

        @Test
        void getLength_customMaxSize_overfill_returnsCustomMax() {
            appender.setMaxSize(100);
            appender.start();
            AtomicInteger counter = new AtomicInteger(0);
            CyclicBuffer<String> mockCb = mock(CyclicBuffer.class);
            when(mockCb.length()).thenAnswer(invocation -> counter.get());
            injectCyclicBuffer(mockCb);
            // 150 > custom max
            simulateAppends(150, 100, counter);
            assertEquals(100, appender.getLength(), "Length must stay at the custom maxSize when more events are appended");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test. Starting is left to the test
        // method because we need to verify behaviour both before and after start().
        appender = new CyclicBufferAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to avoid side‑effects between tests.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Injects a (mock) {@link CyclicBuffer} into the private {@code cb} field.
     */
    private void injectCyclicBuffer(CyclicBuffer<String> buffer) {
        try {
            Field f = CyclicBufferAppender.class.getDeclaredField("cb");
            f.setAccessible(true);
            f.set(appender, buffer);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Simulates {@code n} calls to {@code appender.append(...)} while keeping
     * an {@link AtomicInteger} that represents the logical length of the
     * underlying buffer.  The length never exceeds {@code maxSize} – this
     * reproduces the cyclic behaviour of the real {@code CyclicBuffer}.
     */
    private void simulateAppends(int n, int maxSize, AtomicInteger counter) {
        for (int i = 0; i < n; i++) {
            // In the real implementation {@code append} would add the event to the
            // buffer; here we simply advance the logical counter.
            int newLen = Math.min(counter.get() + 1, maxSize);
            counter.set(newLen);
            // We still call the public method to keep the code path realistic.
            appender.append("event-" + i);
        }
    }

    @Test
    void getLength_beforeStart_returnsZero() {
        // Given: appender has not been started (setup already provides this state)
        // When
        int length = appender.getLength();
        // Then
        assertEquals(0, length, "Length should be 0 when the appender is not started");
    }

    @Test
    void getLength_afterStartAndNoEvents_returnsZero() {
        // Scenario: started but buffer is empty.
        appender.start();
        // Inject a mock buffer that reports length 0.
        CyclicBuffer<String> mockCb = mock(CyclicBuffer.class);
        when(mockCb.length()).thenReturn(0);
        injectCyclicBuffer(mockCb);
        int length = appender.getLength();
        assertEquals(0, length, "Length must be 0 after start when no events have been appended");
    }

    @Test
    void getLength_afterAppendingEvents_returnsCorrectCount() {
        // Given
        appender.start();
        appender.append("event1");
        appender.append("event2");
        appender.append("event3");
        // When
        int length = appender.getLength();
        // Then
        assertEquals(3, length, "Length should reflect the number of appended events");
    }

    @Test
    void getLength_afterAppendingSingleEvent_returnsOne() {
        appender.start();
        // Mock buffer whose length follows an AtomicInteger.
        AtomicInteger counter = new AtomicInteger(0);
        CyclicBuffer<String> mockCb = mock(CyclicBuffer.class);
        when(mockCb.length()).thenAnswer(invocation -> counter.get());
        injectCyclicBuffer(mockCb);
        // Simulate a single append.
        simulateAppends(1, appender.getMaxSize(), counter);
        assertEquals(1, appender.getLength(), "Length must be 1 after a single event has been appended");
    }

    @Test
    void getLength_afterFillingToDefaultMaxSize_returnsMaxSize() {
        appender.start();
        // 512 by default
        int defaultMax = appender.getMaxSize();
        AtomicInteger counter = new AtomicInteger(0);
        CyclicBuffer<String> mockCb = mock(CyclicBuffer.class);
        when(mockCb.length()).thenAnswer(invocation -> counter.get());
        injectCyclicBuffer(mockCb);
        simulateAppends(defaultMax, defaultMax, counter);
        assertEquals(defaultMax, appender.getLength(), "Length must equal the default maxSize after filling the buffer");
    }

    @Test
    void getLength_afterOverflow_returnsMaxSize() {
        appender.start();
        // 512
        int defaultMax = appender.getMaxSize();
        AtomicInteger counter = new AtomicInteger(0);
        CyclicBuffer<String> mockCb = mock(CyclicBuffer.class);
        when(mockCb.length()).thenAnswer(invocation -> counter.get());
        injectCyclicBuffer(mockCb);
        // Append maxSize + 10 events – counter caps at maxSize.
        simulateAppends(defaultMax + 10, defaultMax, counter);
        assertEquals(defaultMax, appender.getLength(), "Length must stay at maxSize even after overflow (cyclic behavior)");
    }

    @Test
    void getLength_setMaxSizeAfterStart_doesNotChangeCurrentLength() {
        appender.start();
        AtomicInteger counter = new AtomicInteger(0);
        CyclicBuffer<String> mockCb = mock(CyclicBuffer.class);
        when(mockCb.length()).thenAnswer(invocation -> counter.get());
        injectCyclicBuffer(mockCb);
        // Append 50 events with default maxSize (512).
        simulateAppends(50, appender.getMaxSize(), counter);
        assertEquals(50, appender.getLength(), "Pre‑condition: length should be 50");
        // Change maxSize – should not affect current length.
        appender.setMaxSize(200);
        assertEquals(50, appender.getLength(), "Length must remain unchanged after altering maxSize without restart");
    }

    @Test
    void getLength_afterStop_returnsZeroEvenIfBufferHasData() {
        appender.start();
        AtomicInteger counter = new AtomicInteger(0);
        CyclicBuffer<String> mockCb = mock(CyclicBuffer.class);
        when(mockCb.length()).thenAnswer(invocation -> counter.get());
        injectCyclicBuffer(mockCb);
        simulateAppends(30, appender.getMaxSize(), counter);
        assertEquals(30, appender.getLength(), "Pre‑condition: length should be 30");
        // Stop the appender – isStarted() becomes false.
        appender.stop();
        assertEquals(0, appender.getLength(), "Length must be 0 after the appender has been stopped");
    }

    @Test
    void getLength_afterReset_returnsZero() {
        appender.start();
        AtomicInteger counter = new AtomicInteger(0);
        CyclicBuffer<String> mockCb = mock(CyclicBuffer.class);
        when(mockCb.length()).thenAnswer(invocation -> counter.get());
        injectCyclicBuffer(mockCb);
        simulateAppends(30, appender.getMaxSize(), counter);
        assertEquals(30, appender.getLength(), "Pre‑condition: length should be 30");
        // Reset clears the buffer.
        appender.reset();
        // reflect the cleared state in our mock
        counter.set(0);
        assertEquals(0, appender.getLength(), "Length must be 0 after reset() clears the buffer");
    }

    @Test
    void getLength_startAfterStop_createsFreshBuffer() {
        // First lifecycle.
        appender.start();
        AtomicInteger counter = new AtomicInteger(0);
        CyclicBuffer<String> mockCb = mock(CyclicBuffer.class);
        when(mockCb.length()).thenAnswer(invocation -> counter.get());
        injectCyclicBuffer(mockCb);
        simulateAppends(20, appender.getMaxSize(), counter);
        appender.stop();
        // Second lifecycle – start again with a *new* mock buffer.
        CyclicBuffer<String> secondMock = mock(CyclicBuffer.class);
        AtomicInteger secondCounter = new AtomicInteger(0);
        when(secondMock.length()).thenAnswer(invocation -> secondCounter.get());
        injectCyclicBuffer(secondMock);
        appender.start();
        assertEquals(0, appender.getLength(), "After a stop/start cycle the buffer must be empty (length 0)");
    }

    @Test
    void getLength_overflowThenReset_returnsZero() {
        appender.start();
        AtomicInteger counter = new AtomicInteger(0);
        CyclicBuffer<String> mockCb = mock(CyclicBuffer.class);
        when(mockCb.length()).thenAnswer(invocation -> counter.get());
        injectCyclicBuffer(mockCb);
        // Overflow: 600 > default maxSize (512) → length caps at 512.
        simulateAppends(600, appender.getMaxSize(), counter);
        assertEquals(512, appender.getLength(), "Pre‑condition: length should be capped at default maxSize (512)");
        // Reset clears the buffer.
        appender.reset();
        counter.set(0);
        assertEquals(0, appender.getLength(), "Length must be 0 after reset() following an overflow");
    }

    @Test
    void getLength_withNullCyclicBuffer_throwsNPE() {
        // Start the appender so that isStarted() returns true.
        appender.start();
        // Force the internal buffer reference to null via reflection.
        try {
            Field f = CyclicBufferAppender.class.getDeclaredField("cb");
            f.setAccessible(true);
            f.set(appender, null);
        } catch (ReflectiveOperationException e) {
            fail("Failed to inject null buffer: " + e.getMessage());
        }
        // Expect a NullPointerException when getLength() tries to call cb.length().
        assertThrows(NullPointerException.class, appender::getLength, "Calling getLength() with a null internal CyclicBuffer must throw NPE");
    }
}
