package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CyanCompositeConverter_getForegroundColorCode_Test {

    private CyanCompositeConverter<Object> converter;

    /**
     * Simple custom class to verify that user‑defined objects are handled.
     */
    static class CustomEvent {
    }

    /**
     * Dummy subclass that pretends to be a subclass of
     * {@code ch.qos.logback.classic.spi.LoggingEvent}.
     * The real superclass is not required for the test because the method under test
     * does not inspect the event type.
     */
    static class SubLoggingEvent {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new CyanCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        converter = null;
    }

    /**
     * Supplies all test cases described in the JSON specification.
     * Each {@link Arguments} contains the event instance and the expected
     * ANSI code (which is the same for every case).
     */
    static Stream<Arguments> eventProvider() {
        return Stream.of(// ----- Group: CyanCompositeConverter#getForegroundColorCode return value -----
        Arguments.of(null, ANSIConstants.CYAN_FG), Arguments.of(new Object(), ANSIConstants.CYAN_FG), Arguments.of("sample string event", ANSIConstants.CYAN_FG), Arguments.of(Integer.valueOf(12345), ANSIConstants.CYAN_FG), // ----- Group: additional cases -----
        Arguments.of(Long.valueOf(123456789L), ANSIConstants.CYAN_FG), Arguments.of(Double.valueOf(3.1415), ANSIConstants.CYAN_FG), Arguments.of(Boolean.TRUE, ANSIConstants.CYAN_FG), Arguments.of(new int[] { 1, 2, 3 }, ANSIConstants.CYAN_FG), Arguments.of(Arrays.asList("a", "b"), ANSIConstants.CYAN_FG), Arguments.of(Collections.emptyMap(), ANSIConstants.CYAN_FG), Arguments.of(new CustomEvent(), ANSIConstants.CYAN_FG), // Use the dummy subclass instead of the unavailable LoggingEvent class
        Arguments.of(new SubLoggingEvent(), ANSIConstants.CYAN_FG), // Lambda as a Runnable
        Arguments.of((Runnable) () -> {
            // no‑op lambda
        }, ANSIConstants.CYAN_FG));
    }

    @Test
    void getForegroundColorCode_returnsCyanConstant() {
        // GIVEN
        // the method does not use the event
        Object mockEvent = new Object();
        // WHEN
        String result = converter.getForegroundColorCode(mockEvent);
        // THEN
        assertEquals(ANSIConstants.CYAN_FG, result, "The foreground color code should be the cyan ANSI constant.");
    }

    /**
     * Parameterized test that feeds a wide variety of event objects (including
     * {@code null}) to {@code getForegroundColorCode}.  The expected result
     * is always the cyan ANSI escape code.
     */
    @ParameterizedTest(name = "[{index}] event = {0}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_returnsCyanConstant_forVariousEvents(Object event) {
        // WHEN
        String result = converter.getForegroundColorCode(event);
        // THEN
        assertEquals(ANSIConstants.CYAN_FG, result, "The foreground color code should always be the cyan ANSI constant.");
    }
}
