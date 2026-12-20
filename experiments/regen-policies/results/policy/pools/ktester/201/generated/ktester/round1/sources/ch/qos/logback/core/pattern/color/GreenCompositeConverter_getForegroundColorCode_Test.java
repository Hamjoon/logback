package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class GreenCompositeConverter_getForegroundColorCode_Test {

    private GreenCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test before each test method
        converter = new GreenCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        converter = null;
    }

    /**
     * Supplies test arguments for {@link #getForegroundColorCode_returnsGreenConstant(Object, String)}.
     *
     * @return a stream of arguments: the event object and a description.
     */
    private static Stream<Arguments> eventProvider() {
        return Stream.of(// Non‑null event – the actual value is irrelevant for this implementation
        Arguments.of(new Object(), "When a non‑null event object is supplied, the method should return GREEN_FG"), // Null event – implementation does not inspect the argument
        Arguments.of(null, "Even when the event argument is null, the method must still return GREEN_FG"));
    }

    @Test
    void getForegroundColorCode_returnsGreenConstant() {
        // given
        // the event is irrelevant for this implementation
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(ANSIConstants.GREEN_FG, result, "The foreground color code should be the ANSI green constant");
    }
}
