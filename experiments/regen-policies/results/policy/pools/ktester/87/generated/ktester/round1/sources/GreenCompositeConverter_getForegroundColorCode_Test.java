package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class GreenCompositeConverter_getForegroundColorCode_Test {

    private GreenCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new GreenCompositeConverter<>();
    }

    /**
     * Supplies the different event instances used by the parameterized test.
     *
     * @return a stream of arguments: (event, expectedAnsiCode)
     */
    static Stream<Arguments> eventProvider() {
        return Stream.of(// Regular String event
        arguments("sample string", ANSIConstants.GREEN_FG), // Integer event
        arguments(123, ANSIConstants.GREEN_FG), // Generic Object event
        arguments(new Object(), ANSIConstants.GREEN_FG), // Null event – should still return the constant without throwing
        arguments(null, ANSIConstants.GREEN_FG));
    }

    @Test
    void getForegroundColorCode_returnsGreenConstant() {
        // given
        // the event is irrelevant for this implementation
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(ANSIConstants.GREEN_FG, result, "The foreground color code should be the GREEN ANSI constant.");
    }

    /**
     * Parameterized test covering a range of possible event objects, including {@code null}.
     * Each case asserts that the returned value is the green foreground ANSI code.
     */
    @ParameterizedTest(name = "{index}: event={0} → expected={1}")
    @MethodSource("eventProvider")
    void testGetForegroundColorCode_WithVariousEvents(Object event, String expected) {
        // when
        String actual = converter.getForegroundColorCode(event);
        // then
        assertEquals(expected, actual, () -> "Expected GREEN ANSI code for event [" + event + "], but got [" + actual + "]");
    }
}
