package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

class GreenCompositeConverter_getForegroundColorCode_Test {

    private GreenCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the converter before each test
        converter = new GreenCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance after each test
        converter = null;
    }

    /**
     * Supplies a stream of arguments representing the different event values
     * described in the JSON test cases.
     */
    static Stream<Arguments> provideEventVariants() {
        // Mock that throws when any method (e.g., toString) is invoked.
        Object mockThrowingObject = mock(Object.class);
        when(mockThrowingObject.toString()).thenThrow(new RuntimeException("toString error"));
        return Stream.of(Arguments.of("sample event", "String event"), Arguments.of(12345, "Integer event"), Arguments.of(null, "null event"), Arguments.of(Boolean.TRUE, "Boolean event"), Arguments.of(3.14, "Double event"), Arguments.of(new int[] { 1, 2, 3 }, "int[] array event"), Arguments.of(Collections.emptyList(), "empty List event"), Arguments.of(mockThrowingObject, "mock object whose methods throw"));
    }

    @Test
    void shouldReturnGreenForegroundColorCode_forNonNullEvent() {
        // given
        Object event = new Object();
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.GREEN_FG, result, "The foreground color code should be the green ANSI constant");
    }

    @Test
    void shouldReturnGreenForegroundColorCode_forNullEvent() {
        // given
        Object event = null;
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.GREEN_FG, result, "The foreground color code should be the green ANSI constant even for null events");
    }

    /**
     * Parameterized test that feeds a variety of event objects (different types,
     * {@code null}, and even a mock that throws on {@code toString()}) to the
     * method under test.  All cases must return the same green ANSI code.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideEventVariants")
    void shouldAlwaysReturnGreenCode_forVariousEvents(Object event, String description) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.GREEN_FG, result, "Expected green ANSI code for event variant: " + description);
    }
}
