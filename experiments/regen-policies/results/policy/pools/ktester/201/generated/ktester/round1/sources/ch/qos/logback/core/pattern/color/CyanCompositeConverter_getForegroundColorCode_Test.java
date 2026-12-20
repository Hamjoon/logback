package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CyanCompositeConverter_getForegroundColorCode_Test {

    // Instance under test
    private CyanCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // The converter does not require any constructor arguments
        converter = new CyanCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        converter = null;
    }

    /**
     * Supplies the different event objects described in the JSON test cases.
     *
     * @return a stream of arguments: description and event instance
     */
    static Stream<Arguments> eventProvider() {
        // Object whose toString() throws an exception
        Object toStringThrowingObject = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        return Stream.of(Arguments.of("When the event argument is null", null), Arguments.of("When a generic Object instance is supplied", new Object()), Arguments.of("When a String representing a log message is passed", "sample log message"), Arguments.of("When an Integer is passed as the event", Integer.valueOf(12345)), Arguments.of("When a Boolean value is supplied", Boolean.TRUE), Arguments.of("When an int array is passed as the event", new int[] { 1, 2, 3 }), Arguments.of("When an empty List instance is provided", Collections.emptyList()), Arguments.of("When a Throwable (Exception) object is supplied", new Exception("test")), Arguments.of("When an object whose toString() throws an exception is passed", toStringThrowingObject), Arguments.of("When a LocalDateTime instance is supplied", LocalDateTime.now()));
    }

    @Test
    void getForegroundColorCode_returnsCyanConstant() {
        // GIVEN
        // the event is not used by the implementation
        Object dummyEvent = null;
        // WHEN
        String result = converter.getForegroundColorCode(dummyEvent);
        // THEN
        assertEquals(ANSIConstants.CYAN_FG, result, "CyanCompositeConverter should return the cyan ANSI foreground code");
    }

    /**
     * Parameterized test that feeds a variety of {@code event} objects into
     * {@link CyanCompositeConverter#getForegroundColorCode(Object)} and asserts
     * that the returned value is always {@link ANSIConstants#CYAN_FG}.
     *
     * @param description textual description of the test case (used only for readability)
     * @param event       the event object supplied to the method under test
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_returnsCyanConstant_forVariousEvents(String description, Object event) {
        // WHEN
        String result = converter.getForegroundColorCode(event);
        // THEN
        assertEquals(ANSIConstants.CYAN_FG, result, "CyanCompositeConverter should return the cyan ANSI foreground code for any event");
    }
}
