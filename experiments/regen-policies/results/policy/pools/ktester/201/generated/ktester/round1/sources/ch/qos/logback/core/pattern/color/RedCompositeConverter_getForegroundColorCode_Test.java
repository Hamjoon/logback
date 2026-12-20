package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

class RedCompositeConverter_getForegroundColorCode_Test {

    private RedCompositeConverter<Object> converter;

    /**
     * Helper class whose {@code toString()} deliberately throws an exception.
     * This verifies that {@code getForegroundColorCode} does not invoke {@code toString()}
     * on the supplied event.
     */
    static class FaultyToString {

        @Override
        public String toString() {
            throw new RuntimeException("Faulty toString invoked");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate a fresh converter for each test.
        converter = new RedCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        converter = null;
    }

    /**
     * Supplies a stream of arguments representing the different event objects
     * described in the JSON test cases.
     */
    static Stream<Arguments> eventProvider() {
        // Simple string
        String stringEvent = "simple string event";
        // java.util.Date instance
        Date dateEvent = new Date();
        // Custom object (just a plain Object)
        Object customObject = new Object();
        // Integer
        Integer intEvent = 42;
        // Boolean
        Boolean boolEvent = true;
        // int array
        int[] intArray = new int[] { 1, 2, 3 };
        // List instance
        List<String> listEvent = Arrays.asList("alpha", "beta");
        // Enum constant
        DayOfWeek enumEvent = DayOfWeek.MONDAY;
        // Object whose toString throws an exception
        FaultyToString faultyEvent = new FaultyToString();
        // Lambda (Supplier<String>)
        Supplier<String> lambdaEvent = () -> "test";
        // Null event
        Object nullEvent = null;
        return Stream.of(Arguments.of(nullEvent), Arguments.of(stringEvent), Arguments.of(dateEvent), Arguments.of(customObject), Arguments.of(intEvent), Arguments.of(boolEvent), Arguments.of(intArray), Arguments.of(listEvent), Arguments.of(enumEvent), Arguments.of(faultyEvent), Arguments.of(lambdaEvent));
    }

    @Test
    @DisplayName("getForegroundColorCode should return the ANSI red foreground code")
    void getForegroundColorCode_returnsRedCode() {
        // given
        // the event is irrelevant for this implementation
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(ANSIConstants.RED_FG, result, "The foreground color code should be the ANSI red constant");
    }

    @Test
    @DisplayName("getForegroundColorCode should handle null event")
    void getForegroundColorCode_handlesNullEvent() {
        // when
        String result = converter.getForegroundColorCode(null);
        // then
        assertEquals(ANSIConstants.RED_FG, result, "Even with a null event the method should return the ANSI red constant");
    }

    /**
     * Parameterized test that feeds a large collection of diverse event objects
     * to {@link RedCompositeConverter#getForegroundColorCode(Object)} and asserts
     * that the returned value is always the red ANSI constant.
     */
    @ParameterizedTest(name = "{index} => event={0}")
    @MethodSource("eventProvider")
    @DisplayName("getForegroundColorCode should always return RED_FG for any event")
    void getForegroundColorCode_returnsRedForVariousEvents(Object event) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.RED_FG, result, "Method must ignore the event and always return RED_FG");
    }
}
