package ch.qos.logback.core.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class Duration_getMilliseconds_Test {

    private static Stream<Arguments> provideBuildByMilliseconds() {
        return Stream.of(// Zero milliseconds
        Arguments.of(0.0, 0L), // Positive integer milliseconds
        Arguments.of(1234.0, 1234L), // Negative milliseconds (allowed)
        Arguments.of(-500.0, -500L), // Fractional positive value – should be truncated toward zero
        Arguments.of(1234.9, 1234L), // Fractional negative value – truncation also toward zero
        Arguments.of(-1234.9, -1234L));
    }

    private static Stream<Arguments> provideBuildBySeconds() {
        return Stream.of(// Zero seconds
        Arguments.of(0.0, 0L), // Positive fractional seconds
        Arguments.of(2.5, 2500L), // Negative whole seconds
        Arguments.of(-3.0, -3000L), // Positive fractional with many decimals – truncation expected
        Arguments.of(1.2345, 1234L), // Negative fractional – truncation toward zero
        Arguments.of(-1.987, -1987L));
    }

    @ParameterizedTest
    @MethodSource("provideBuildByMilliseconds")
    void testBuildByMilliseconds(double input, long expected) {
        Duration d = Duration.buildByMilliseconds(input);
        assertEquals(expected, d.getMilliseconds(), () -> String.format("buildByMilliseconds(%s) should return %d ms", input, expected));
    }

    @ParameterizedTest
    @MethodSource("provideBuildBySeconds")
    void testBuildBySeconds(double input, long expected) {
        Duration d = Duration.buildBySeconds(input);
        assertEquals(expected, d.getMilliseconds(), () -> String.format("buildBySeconds(%s) should return %d ms", input, expected));
    }
}
