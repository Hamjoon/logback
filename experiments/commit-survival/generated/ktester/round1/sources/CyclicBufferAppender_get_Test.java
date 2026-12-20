package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_get_Test {

    private CyclicBufferAppender<String> appender;

    @Nested
    @DisplayName("CyclicBufferAppender.get(int) – Started state")
    class StartedState {

        @BeforeEach
        void start() {
            startAppender();
            appender.append("first-event");
        }

        @Test
        @DisplayName("get(0) returns the stored event")
        void getZeroReturnsFirstEvent() {
            assertEquals("first-event", appender.get(0), "When started, get(0) should return the first appended element");
        }

        @Test
        @DisplayName("get(3) propagates IndexOutOfBoundsException")
        void getOutOfRangeThrows() {
            assertThrows(IndexOutOfBoundsException.class, () -> appender.get(3), "Requesting an index larger than the buffer size must throw");
        }

        @Test
        @DisplayName("get(-1) propagates IndexOutOfBoundsException")
        void getNegativeIndexThrows() {
            assertThrows(IndexOutOfBoundsException.class, () -> appender.get(-1), "Negative indices must result in IndexOutOfBoundsException");
        }
    }

    @Nested
    @DisplayName("CyclicBufferAppender.get(int) – Not started state")
    class NotStartedState {

        @Test
        @DisplayName("any index returns null when appender is not started")
        void getReturnsNullRegardlessOfIndex() {
            // No start()
            assertAll(() -> assertNull(appender.get(0), "Index 0 should yield null"), () -> assertNull(appender.get(5), "Positive out‑of‑range index should yield null"), () -> assertNull(appender.get(-2), "Negative index should also yield null"));
        }
    }

    @Nested
    @DisplayName("CyclicBufferAppender.get(int) – Started with multiple elements")
    class MultipleElements {

        @BeforeEach
        void startAndAppend() {
            startAppender();
            appender.append("first-event");
            appender.append("second-event");
            appender.append("third-event");
        }

        @Test
        @DisplayName("get(0) returns the oldest (first) event")
        void getZeroReturnsOldest() {
            assertEquals("first-event", appender.get(0));
        }

        @Test
        @DisplayName("get(2) returns the newest (third) event")
        void getTwoReturnsNewest() {
            assertEquals("third-event", appender.get(2));
        }

        @Test
        @DisplayName("get(3) throws IndexOutOfBoundsException")
        void getEqualToSizeThrows() {
            assertThrows(IndexOutOfBoundsException.class, () -> appender.get(3));
        }
    }

    @Nested
    @DisplayName("CyclicBufferAppender.get(int) – Buffer overflow (cyclic behavior)")
    class BufferOverflow {

        @BeforeEach
        void startAndOverflow() {
            // set maxSize to 3 so that the fourth append overwrites the first
            startAppenderWithMaxSize(3);
            appender.append("event1");
            appender.append("event2");
            appender.append("event3");
            // causes overflow, buffer now holds event2..event4
            appender.append("event4");
        }

        @Test
        @DisplayName("get(0) returns the oldest retained event (event2)")
        void getZeroReturnsEvent2() {
            assertEquals("event2", appender.get(0));
        }

        @Test
        @DisplayName("get(2) returns the newest retained event (event4)")
        void getTwoReturnsEvent4() {
            assertEquals("event4", appender.get(2));
        }

        @Test
        @DisplayName("negative index still throws IndexOutOfBoundsException")
        void negativeIndexThrows() {
            assertThrows(IndexOutOfBoundsException.class, () -> appender.get(-1));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and start it so that the
        // buffer is usable.
        appender = new CyclicBufferAppender<>();
        appender.start();
        // when the scenario requires a started appender.
        appender = new CyclicBufferAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Starts the appender with the default maxSize (512).
     */
    private void startAppender() {
        appender.start();
    }

    /**
     * Starts the appender after setting a custom maxSize.
     */
    private void startAppenderWithMaxSize(int maxSize) {
        appender.setMaxSize(maxSize);
        appender.start();
    }

    /**
     * Uses reflection to set the private {@code cb} field to {@code null}.
     */
    private void nullifyInternalBuffer() throws Exception {
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(appender, null);
    }

    @Test
    void getReturnsAppendedElementWhenStarted() {
        // given
        appender.append("first");
        appender.append("second");
        appender.append("third");
        // when
        // should retrieve "second"
        String result = appender.get(1);
        // then
        assertEquals("second", result, "get(1) should return the second appended element");
    }

    @Test
    void getReturnsNullWhenAppenderNotStarted() {
        // given
        CyclicBufferAppender<String> notStartedAppender = new CyclicBufferAppender<>();
        // note: we deliberately do NOT call start()
        // when
        String result = notStartedAppender.get(0);
        // then
        assertNull(result, "get() should return null when the appender has not been started");
    }

    @Test
    void getHandlesZeroIndexCorrectly() {
        // given
        appender.append("only one");
        // when
        String result = appender.get(0);
        // then
        assertEquals("only one", result, "get(0) should return the first (and only) element");
    }

    @Test
    void getReturnsNullForOutOfRangeIndexWhenStarted() {
        // given
        appender.append("elem");
        // when
        // index beyond current length
        String result = appender.get(5);
        // then
        // The underlying CyclicBuffer throws IndexOutOfBoundsException,
        // but the contract of get() does not swallow it.
        // We assert that the exception propagates.
        assertThrows(IndexOutOfBoundsException.class, () -> appender.get(5));
    }

    @Test
    @DisplayName("Started but empty buffer – get(0) throws")
    void startedEmptyBufferThrows() {
        // no events appended
        startAppender();
        assertThrows(IndexOutOfBoundsException.class, () -> appender.get(0), "Calling get on an empty, started buffer must throw");
    }

    @Test
    @DisplayName("After reset, buffer is empty and get throws")
    void afterResetThrows() {
        startAppender();
        appender.append("a");
        appender.append("b");
        // clears internal CyclicBuffer
        appender.reset();
        assertThrows(IndexOutOfBoundsException.class, () -> appender.get(0), "After reset, any get should throw IndexOutOfBoundsException");
    }

    @Test
    @DisplayName("After stop, get returns null irrespective of index")
    void afterStopReturnsNull() {
        startAppender();
        appender.append("x");
        appender.append("y");
        // transition to not‑started state
        appender.stop();
        assertAll(() -> assertNull(appender.get(0), "Index 0 after stop should be null"), () -> assertNull(appender.get(1), "Index 1 after stop should be null"));
    }

    @Test
    @DisplayName("Started with internal buffer set to null throws NPE")
    void startedWithNullInternalBufferThrows() throws Exception {
        startAppender();
        // force the private 'cb' field to null
        nullifyInternalBuffer();
        assertThrows(NullPointerException.class, () -> appender.get(0), "Delegating to a null CyclicBuffer must result in NPE");
    }
}
