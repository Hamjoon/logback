package ch.qos.logback.core.read;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_get_Test {

    private CyclicBufferAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and start it so that the
        // internal CyclicBuffer is instantiated.
        appender = new CyclicBufferAppender<>();
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender to release any resources it may hold.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Append {@code count} events named "event-0", "event-1", …
     */
    private void appendEvents(int count) {
        for (int i = 0; i < count; i++) {
            appender.append("event-" + i);
        }
    }

    /**
     * Set the internal CyclicBuffer's max size before the buffer is created.
     */
    private void setMaxSize(int maxSize) {
        appender.setMaxSize(maxSize);
    }

    /**
     * Force the private field {@code cb} to {@code null} via reflection.
     */
    private void nullifyInternalBuffer() throws Exception {
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(appender, null);
    }

    /**
     * Clear the internal buffer via reflection (used by a few tests).
     */
    private void resetAppender() throws Exception {
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        @SuppressWarnings("unchecked")
        CyclicBuffer<String> cb = (CyclicBuffer<String>) cbField.get(appender);
        if (cb != null) {
            cb.clear();
        }
    }

    private static Stream<Arguments> provideStartedSuccessCases() {
        return Stream.of(
                Arguments.of(0, "event-0", 1),
                Arguments.of(2, "event-2", 3)
        );
    }

    private static Stream<Arguments> provideStartedExceptionCases() {
        return Stream.of(
                Arguments.of(-1, IndexOutOfBoundsException.class, 3),
                Arguments.of(10, IndexOutOfBoundsException.class, 5)
        );
    }

    private static Stream<Arguments> provideNotStartedCases() {
        return Stream.of(
                Arguments.of(0),
                Arguments.of(5)
        );
    }

    @Test
    void getReturnsElementWhenStarted() {
        // given
        String expected = "test-event";
        appender.append(expected);
        // when
        String actual = appender.get(0);
        // then
        assertEquals(expected, actual, "get(0) should return the appended element when the appender is started");
    }

    @Test
    void getReturnsNullWhenNotStarted() {
        // given
        appender.stop(); // ensure the appender is not started
        // when
        String result = appender.get(0);
        // then
        assertNull(result, "get(i) should return null when the appender has not been started");
    }

    @ParameterizedTest(name = "[started] get({0}) returns \"{1}\" after {2} appends")
    @MethodSource("provideStartedSuccessCases")
    void getReturnsCorrectElementWhenStarted(int index, String expected, int eventsToAppend) {
        // given
        appendEvents(eventsToAppend);
        // when
        String actual = appender.get(index);
        // then
        assertEquals(expected, actual,
                () -> String.format("Expected get(%d) to return \"%s\" after %d appends", index, expected, eventsToAppend));
    }

    @ParameterizedTest(name = "[started] get({0}) throws {1}")
    @MethodSource("provideStartedExceptionCases")
    void getThrowsWhenIndexInvalid(int index, Class<? extends Throwable> exception, int eventsToAppend) {
        // given
        appendEvents(eventsToAppend);
        // when / then
        assertThrows(exception, () -> appender.get(index),
                () -> String.format("Expected get(%d) to throw %s", index, exception.getSimpleName()));
    }

    @Test
    void getReturnsNullAfterResetForIndexZero() throws Exception {
        // given
        appendEvents(3);
        // clears the buffer
        resetAppender();
        // when
        String result = appender.get(0);
        // then
        assertNull(result, "After reset, get(0) should return null because the buffer is empty");
    }

    @Test
    void getThrowsAfterResetForNonZeroIndex() throws Exception {
        // given
        appendEvents(3);
        // clears the buffer
        resetAppender();
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> appender.get(1),
                "After reset, any index > 0 should throw IndexOutOfBoundsException");
    }

    @Test
    void getReturnsCorrectElementsAfterWrap() {
        // given
        setMaxSize(5);               // buffer can hold 5 elements
        appendEvents(6);            // event-0 … event-5, oldest (event-0) overwritten
        // when / then
        assertEquals("event-5", appender.get(0),
                "After overflow, get(0) should return the newest element (event-5)");
        assertEquals("event-1", appender.get(4),
                "After overflow, get(4) should return the element that is now at logical index 4 (event-1)");
        assertEquals("event-3", appender.get(2),
                "After overflow, get(2) should return the third newest element (event-3)");
    }

    @Test
    void getFirstAndLastWhenBufferExactlyFull() {
        // given
        int maxSize = 512;
        setMaxSize(maxSize);        // explicit max size
        appendEvents(maxSize);       // fills buffer completely
        // when / then
        assertEquals("event-0", appender.get(0),
                "With a full buffer, get(0) should return the first inserted event");
        assertEquals("event-511", appender.get(511),
                "With a full buffer, get(511) should return the last inserted event");
    }

    @Test
    void getThrowsWhenIndexEqualsMaxSize() {
        // given
        int maxSize = 512;
        setMaxSize(maxSize);
        appendEvents(maxSize);       // buffer is full
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> appender.get(512),
                "Index equal to maxSize should be out of bounds and throw IndexOutOfBoundsException");
    }

    @Test
    void getThrowsNullPointerExceptionWhenInternalBufferIsNull() throws Exception {
        // given
        nullifyInternalBuffer();      // force internal buffer to null
        // when / then
        assertThrows(NullPointerException.class, () -> appender.get(0),
                "If internal CyclicBuffer is null, get(0) should throw NullPointerException");
    }
}