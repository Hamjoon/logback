package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_append_Test {

    private CyclicBufferAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test. Starting is left to the test
        // method because we want to verify behaviour both when started and when not.
        appender = new CyclicBufferAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped so that it does not interfere with other tests.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void appendAddsEventWhenStarted() {
        // given
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // when
        appender.append("first event");
        // then
        assertEquals(1, appender.getLength(), "Length should be 1 after a single append");
        assertEquals("first event", appender.get(0), "Stored event should match the appended value");
    }

    @Test
    void appendIsIgnoredWhenNotStarted() {
        // given
        assertFalse(appender.isStarted(), "Appender should be not started by default");
        // when
        appender.append("ignored event");
        // then
        assertEquals(0, appender.getLength(), "Length must remain 0 because appender is not started");
    }

    @Test
    void appendRespectsCyclicBehaviour() {
        // given
        // keep only the latest 3 events
        appender.setMaxSize(3);
        appender.start();
        // when – add four events, which is one more than the buffer size
        appender.append("event-0");
        appender.append("event-1");
        appender.append("event-2");
        appender.append("event-3");
        // then – buffer length should be equal to maxSize
        assertEquals(3, appender.getLength(), "Length should be capped at the configured maxSize");
        // The oldest event ("event-0") must have been overwritten.
        // The buffer now contains event-1, event-2, event-3 in that order.
        assertEquals("event-1", appender.get(0), "Index 0 should contain the second inserted event");
        assertEquals("event-2", appender.get(1), "Index 1 should contain the third inserted event");
        assertEquals("event-3", appender.get(2), "Index 2 should contain the fourth inserted event");
    }

    @Test
    void appendMultipleEventsWhenStarted() {
        // given
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // when – first event
        appender.append("First event");
        // then
        assertEquals(1, appender.getLength(), "Length should be 1 after first append");
        assertEquals("First event", appender.get(0), "First stored event must match");
        // when – second event
        appender.append("Second event");
        // then
        assertEquals(2, appender.getLength(), "Length should be 2 after second append");
        assertEquals("Second event", appender.get(1), "Second stored event must match");
    }

    @Test
    void appendNullEventIsStoredWhenStarted() {
        // given
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // when
        appender.append(null);
        // then
        assertEquals(1, appender.getLength(), "Length should be 1 after appending null");
        assertNull(appender.get(0), "The stored entry should be null");
    }

    @ParameterizedTest(name = "[{index}] append ''{0}'' when started")
    @CsvSource({ "'First event',0,'First event'", "'Second event',1,'Second event'" })
    void appendWhenStarted_Parameterized(String event, int expectedIndex, String expectedValue) {
        // given
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // when – append the supplied event
        appender.append(event);
        // then – only one element should be present and it must match the appended value
        assertEquals(1, appender.getLength(), "Length should be 1 after a single append operation");
        assertEquals(event, appender.get(0), "Stored value at index 0 must match the appended event");
    }

    @ParameterizedTest(name = "[{index}] append null when started")
    @CsvSource({ "null" })
    void appendNullEvent_Parameterized(String ignored) {
        // The CSV value is unused; the purpose is only to drive a parameterised test.
        // given
        appender.start();
        assertTrue(appender.isStarted(), "Appender should be started");
        // when
        appender.append(null);
        // then
        assertEquals(1, appender.getLength(), "Length should be 1 after appending null");
        assertNull(appender.get(0), "Stored entry must be null");
    }
}
