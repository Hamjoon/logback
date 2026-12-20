package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class BoldWhiteCompositeConverter_getForegroundColorCode_Test {

    // Instance of the class under test
    private BoldWhiteCompositeConverter<Object> converter;

    /**
     * Simple domain‑specific class used in one of the test cases.
     */
    static class CustomLogEvent {

        private final String message;

        CustomLogEvent(String message) {
            this.message = message;
        }

        @Override
        public String toString() {
            return "CustomLogEvent{" + "message='" + message + '\'' + '}';
        }
    }

    /**
     * An object whose {@code toString()} deliberately throws an exception.
     * The converter must not invoke {@code toString()}, so the exception
     * should never surface during the test.
     */
    static class BadToStringObject {

        @Override
        public String toString() {
            throw new RuntimeException("boom");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new BoldWhiteCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

    /**
     * Supplies a stream of arguments covering all test cases described in the
     * JSON specification. Each argument consists of an event instance and the
     * expected ANSI code.
     *
     * @return a stream of {@link Arguments}
     */
    private static Stream<Arguments> provideEvents() {
        String boldWhite = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        return Stream.of(// null event
        Arguments.of(null, boldWhite), // generic non‑null object
        Arguments.of(new Object(), boldWhite), // domain‑specific custom log event
        Arguments.of(new CustomLogEvent("msg"), boldWhite), // Integer (autoboxed primitive)
        Arguments.of(Integer.valueOf(42), boldWhite), // String instance
        Arguments.of("sample string", boldWhite), // int array
        Arguments.of(new int[] { 1, 2, 3 }, boldWhite), // empty List
        Arguments.of(Collections.emptyList(), boldWhite), // lambda expression (Runnable)
        Arguments.of((Runnable) () -> {
            // no‑op
        }, boldWhite), // object with a toString() that throws
        Arguments.of(new BadToStringObject(), boldWhite));
    }

    @Test
    void getForegroundColorCode_returnsBoldWhite() {
        // GIVEN
        // the event is not used by the implementation
        Object dummyEvent = null;
        // WHEN
        String result = converter.getForegroundColorCode(dummyEvent);
        // THEN
        // Expected value is the concatenation of the ANSI bold code and the white foreground code
        String expected = ANSIConstants.BOLD + ANSIConstants.WHITE_FG;
        assertEquals(expected, result, "BoldWhiteCompositeConverter should return BOLD + WHITE_FG as the foreground color code");
    }

    /**
     * Parameterized test that verifies the converter returns the same bold‑white
     * ANSI code for a wide variety of event objects.
     *
     * @param event    the event instance passed to {@code getForegroundColorCode}
     * @param expected the expected ANSI escape sequence (BOLD + WHITE_FG)
     */
    @ParameterizedTest(name = "{index}: event={0}")
    @MethodSource("provideEvents")
    void getForegroundColorCode_returnsBoldWhite_forVariousEvents(Object event, String expected) {
        // WHEN
        String result = converter.getForegroundColorCode(event);
        // THEN
        assertEquals(expected, result, "BoldWhiteCompositeConverter should always return BOLD + WHITE_FG regardless of the event");
    }
}
