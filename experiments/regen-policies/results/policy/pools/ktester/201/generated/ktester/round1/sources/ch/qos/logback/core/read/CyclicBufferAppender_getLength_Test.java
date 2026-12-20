package ch.qos.logback.core.read;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CyclicBufferAppender_getLength_Test {

    private CyclicBufferAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test; it will be started explicitly where required.
        appender = new CyclicBufferAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void getLength_returnsZeroWhenAppenderNotStarted() {
        // Given: a newly created appender that has NOT been started
        // When
        int length = appender.getLength();
        // Then
        assertEquals(0, length, "Length should be 0 when the appender is not started");
    }

    @Test
    void getLength_returnsZeroWhenStartedAndNoEvents() {
        // Given
        appender.start();
        // When
        int length = appender.getLength();
        // Then
        assertEquals(0, length, "Length should be 0 when no events have been appended");
    }

    @Test
    void getLength_reflectsNumberOfAppendedEvents() {
        // Given
        appender.start();
        appender.append("event1");
        appender.append("event2");
        appender.append("event3");
        // When
        int length = appender.getLength();
        // Then
        assertEquals(3, length, "Length should match the number of appended events");
    }

    @Test
    void getLength_returnsZeroAfterReset() {
        // Given
        appender.start();
        appender.append("first");
        appender.append("second");
        assertEquals(2, appender.getLength(), "Pre‑condition: length should be 2 before reset");
        // When
        appender.reset();
        // Then
        assertEquals(0, appender.getLength(), "Length should be 0 after reset");
    }

    /**
     * Test case derived from the JSON specification:
     * <pre>
     * {
     *   "group": "test_getLength_when_started_and_cyclicBuffer_is_null",
     *   "cases": [
     *     {
     *       "input": [],
     *       "expected": "NullPointerException",
     *       "description": "Calls getLength() after start() when the internal CyclicBuffer (cb) was never initialized,
     *                       causing a NullPointerException on cb.length()."
     *     }
     *   ]
     * }
     * </pre>
     *
     * <p>The internal {@code cb} field is deliberately nulled via reflection after {@code start()}
     * to simulate the mis‑initialisation scenario.</p>
     */
    @Test
    void getLength_throwsNullPointerException_whenCyclicBufferIsNull() throws Exception {
        // Given: start the appender (which would normally initialise cb)
        appender.start();
        // Force the internal CyclicBuffer to be null using reflection
        Field cbField = CyclicBufferAppender.class.getDeclaredField("cb");
        cbField.setAccessible(true);
        cbField.set(appender, null);
        // When / Then: invoking getLength() should throw NPE because cb is null
        assertThrows(NullPointerException.class, () -> appender.getLength(), "Expected NullPointerException when internal CyclicBuffer is null");
    }
}
