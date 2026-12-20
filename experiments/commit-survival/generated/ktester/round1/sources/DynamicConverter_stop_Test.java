package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_stop_Test {

    /**
     * The concrete instance used in the tests.
     */
    private DynamicConverter<Object> converter;

    /**
     * Simple concrete implementation of {@link DynamicConverter}.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public void start() {
            // The real implementation would contain more logic; for this test we only
            // need to set the protected {@code started} flag.
            this.started = true;
        }

        @Override
        public String convert(Object event) {
            // No conversion logic is required for the stop() tests.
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
        // Explicitly nullify the reference; helps the garbage collector in long test suites.
        converter = null;
    }

    @Test
    @DisplayName("stop() should set started flag to false after start()")
    void stopResetsStartedFlag() {
        // Given: the converter has been started
        converter.start();
        assertTrue(converter.isStarted(), "Converter should be started after start()");
        // When: stop() is invoked
        converter.stop();
        // Then: the started flag must be false
        assertFalse(converter.isStarted(), "Converter should not be started after stop()");
    }

    @Test
    @DisplayName("stop() on an already stopped converter leaves started flag false")
    void stopWhenAlreadyStopped() {
        // Given: the converter has never been started (started == false by default)
        assertFalse(converter.isStarted(), "Converter should be initially not started");
        // When: stop() is invoked
        converter.stop();
        // Then: the started flag remains false and no exception is thrown
        assertFalse(converter.isStarted(), "Converter should remain not started after stop()");
    }

    @Test
    @DisplayName("stop() is idempotent – repeated calls keep started flag false")
    void stopIsIdempotentWhenCalledMultipleTimes() {
        // Given: the converter is started once
        converter.start();
        assertTrue(converter.isStarted(), "Precondition: converter must be started");
        // When: stop() is called the first time
        converter.stop();
        assertFalse(converter.isStarted(), "After first stop, converter must not be started");
        // And: stop() is called again (second time)
        converter.stop();
        // Then: the started flag is still false (no state change, no exception)
        assertFalse(converter.isStarted(), "After second stop, converter should still be not started (idempotent behavior)");
    }

    @Test
    @DisplayName("stop() does not alter the option list")
    void stopDoesNotChangeOptionList() throws Exception {
        // Prepare a concrete list of options
        List<String> originalOptions = Arrays.asList("opt1", "opt2");
        // Use the public API to set the option list
        converter.setOptionList(originalOptions);
        // Verify that the list was set (reflection is used to call the protected getter)
        Method getOptionListMethod = DynamicConverter.class.getDeclaredMethod("getOptionList");
        getOptionListMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> beforeStop = (List<String>) getOptionListMethod.invoke(converter);
        assertEquals(originalOptions, beforeStop, "Option list should match the one set before calling stop()");
        // Start the converter to simulate normal lifecycle usage
        converter.start();
        assertTrue(converter.isStarted(), "Converter should be started before stop()");
        // Invoke stop()
        converter.stop();
        assertFalse(converter.isStarted(), "Converter should be stopped after stop()");
        // Retrieve the option list again and ensure it is unchanged
        @SuppressWarnings("unchecked")
        List<String> afterStop = (List<String>) getOptionListMethod.invoke(converter);
        assertEquals(originalOptions, afterStop, "Option list must remain unchanged after stop()");
    }
}
