package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_start_Test {

    private TestDynamicConverter converter;

    /**
     * Simple concrete implementation used only for testing the base class behaviour.
     */
    private static class TestDynamicConverter extends DynamicConverter<String> {

        @Override
        public String convert(String event) {
            // No conversion logic needed for the start() tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        converter = new TestDynamicConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; not strictly required but keeps the pattern clear.
        converter = null;
    }

    @Test
    void start_shouldSetStartedFlagToTrue() {
        // Given: a freshly constructed converter (started == false by default)
        assertFalse(converter.isStarted(), "Converter should not be started before invoking start()");
        // When: start() is called
        converter.start();
        // Then: the started flag must be true and isStarted() must reflect it
        assertTrue(converter.isStarted(), "Converter should be started after invoking start()");
    }

    @Test
    void start_calledMultipleTimes_shouldRemainStarted() {
        // Given: start the converter once
        converter.start();
        assertTrue(converter.isStarted(), "Converter should be started after first start()");
        // When: start() is called again
        converter.start();
        // Then: the state must still be started (idempotent behaviour)
        assertTrue(converter.isStarted(), "Converter should remain started after subsequent start() calls");
    }

    /**
     * Verify the initial state of a newly instantiated {@link DynamicConverter}
     * subclass – it should not be started.
     */
    @Test
    void start_initialState_isNotStarted() {
        assertFalse(converter.isStarted(), "Converter should not be started before invoking start()");
    }

    /**
     * Call {@code start()} once and ensure the internal {@code started} flag is set
     * to {@code true}.
     */
    @Test
    void start_once_setsStartedFlag() {
        // When
        converter.start();
        // Then
        assertTrue(converter.isStarted(), "Converter should be started after invoking start() once");
    }

    /**
     * Invoke {@code start()} multiple times and confirm that the converter remains
     * in the started state without throwing or altering the flag (idempotent behaviour).
     */
    @Test
    void start_multipleCalls_remainsStarted() {
        // First call
        converter.start();
        assertTrue(converter.isStarted(), "Converter should be started after first start()");
        // Second call – should be a no‑op regarding state
        converter.start();
        // Verify state is still started
        assertTrue(converter.isStarted(), "Converter should remain started after subsequent start() calls");
    }

    /**
     * Validate that {@code start()} executes without throwing any exception and
     * has a {@code void} return type.
     */
    @Test
    void start_noExceptionAndVoidReturn() {
        // The method is void; we simply ensure it does not throw.
        Assertions.assertDoesNotThrow(() -> converter.start(), "start() should not throw any exception");
    }
}
