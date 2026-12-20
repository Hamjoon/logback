package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class GrayCompositeConverter_getForegroundColorCode_Test {

    private GrayCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh instance of the converter under test
        converter = new GrayCompositeConverter<>();
    }

    /**
     * Provides a stream of test arguments:
     * <ul>
     *   <li>{@code null} event – the method should still return the gray ANSI code.</li>
     *   <li>non‑null dummy event – the method should ignore the argument and return the same code.</li>
     * </ul>
     */
    private static Stream<Arguments> eventProvider() {
        return Stream.of(arguments(null, BOLD + BLACK_FG), arguments(new Object(), BOLD + BLACK_FG));
    }

//     @Test
//     void getForegroundColorCode_returnsBoldBlackForeground() {
//         // WHEN: invoke the method under test with the supplied event
//         String result = converter.getForegroundColorCode(event);
//         // THEN: the result must be the ANSI sequence for bold black (gray)
//         assertEquals(expected, result, () -> "Expected ANSI code for bold black foreground, but got: " + result);
//     }

    @Test
    void getForegroundColorCode_handlesNullEvent() {
        // GIVEN
        // event is null – the implementation does not inspect the argument
        // WHEN
        String result = converter.getForegroundColorCode(null);
        // THEN
        assertEquals(BOLD + BLACK_FG, result, "Even when the event is null the method should return the gray ANSI code.");
    }
}