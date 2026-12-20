package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.GREEN_FG;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.Collections;
import java.util.stream.Stream;

class BoldGreenCompositeConverter_getForegroundColorCode_Test {

    /**
     * Supplies the two basic test inputs: a generic Object and {@code null}.
     */
    static Stream<Arguments> basicEventProvider() {
        return Stream.of(Arguments.of(new Object()), Arguments.of((Object) null));
    }

    /**
     * Supplies a range of event instances covering the additional test cases.
     */
    static Stream<Arguments> diverseEventProvider() {
        // Event whose toString() throws – we never call toString(), so no exception should surface.
        Object throwingToString = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("unexpected");
            }
        };
        return Stream.of(// String instance
        Arguments.of("sample text"), // Integer instance
        Arguments.of(Integer.valueOf(123)), // Primitive int array
        Arguments.of(new int[] { 1, 2, 3 }), // Empty List
        Arguments.of(Collections.emptyList()), // Object with faulty toString()
        Arguments.of(throwingToString));
    }

    @Test
    void getForegroundColorCode_returnsBoldGreen() {
        // Arrange
        BoldGreenCompositeConverter<String> converter = new BoldGreenCompositeConverter<>();
        // Act
        String result = converter.getForegroundColorCode("any-event");
        // Assert
        assertEquals(BOLD + GREEN_FG, result, "The foreground color code should be the ANSI sequence for bold green.");
    }

    @Test
    void getForegroundColorCode_handlesNullEvent() {
        // Arrange
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        // Act
        String result = converter.getForegroundColorCode(null);
        // Assert
        assertEquals(BOLD + GREEN_FG, result, "The method must ignore the event argument and still return bold green.");
    }

    /**
     * Verifies that the method returns the bold‑green ANSI code for a regular
     * non‑null event and for a {@code null} event.
     */
    @ParameterizedTest(name = "{index} ⇒ event={0}")
    @MethodSource("basicEventProvider")
    void getForegroundColorCode_basicScenarios(Object event) {
        // Arrange
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        // Act
        String result = converter.getForegroundColorCode(event);
        // Assert
        assertEquals(BOLD + GREEN_FG, result, "The foreground color code should always be the ANSI sequence for bold green.");
    }

    /**
     * Verifies that the method ignores the type and content of the supplied event.
     * The expected result is always the bold‑green ANSI code.
     */
    @ParameterizedTest(name = "{index} ⇒ event={0}")
    @MethodSource("diverseEventProvider")
    void getForegroundColorCode_additionalScenarios(Object event) {
        // Arrange
        BoldGreenCompositeConverter<Object> converter = new BoldGreenCompositeConverter<>();
        // Act
        String result = converter.getForegroundColorCode(event);
        // Assert
        assertEquals(BOLD + GREEN_FG, result, "Regardless of event type/value, the method must return bold‑green ANSI code.");
    }
}
