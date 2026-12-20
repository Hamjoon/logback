package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class GrayCompositeConverter_getForegroundColorCode_Test {

    private GrayCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test before each test method
        converter = new GrayCompositeConverter<>();
    }

    /**
     * Supplies a range of event objects to the parameterized test.
     *
     * @return a stream of arguments: the event value and the expected result
     */
    static Stream<Arguments> provideEvents() {
        return Stream.of(// null event
        Arguments.of(null, BOLD + BLACK_FG), // empty string
        Arguments.of("", BOLD + BLACK_FG), // regular non‑null string
        Arguments.of("Sample log event", BOLD + BLACK_FG), // integer (different type)
        Arguments.of(12345, BOLD + BLACK_FG), // generic Object instance
        Arguments.of(new Object(), BOLD + BLACK_FG));
    }

    @Test
    void getForegroundColorCode_returnsBoldBlack_forNonNullEvent() {
        // given
        Object event = new Object();
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(BOLD + BLACK_FG, result, "GrayCompositeConverter should return the ANSI code for bold black (gray) foreground");
    }

    @Test
    void getForegroundColorCode_returnsBoldBlack_forNullEvent() {
        // given
        Object event = null;
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(BOLD + BLACK_FG, result, "GrayCompositeConverter should return the same ANSI code even when the event is null");
    }

    /**
     * Parameterized test that verifies the converter always returns the same
     * ANSI colour code (bold + black) for any kind of {@code event} argument.
     *
     * @param event    the input supplied to {@code getForegroundColorCode}
     * @param expected the expected ANSI escape sequence (always BOLD + BLACK_FG)
     */
    @ParameterizedTest(name = "{index} => event={0}")
    @MethodSource("provideEvents")
    void testGetForegroundColorCode(Object event, String expected) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(expected, result, "GrayCompositeConverter should always return the ANSI code for bold black (gray) foreground");
    }
}