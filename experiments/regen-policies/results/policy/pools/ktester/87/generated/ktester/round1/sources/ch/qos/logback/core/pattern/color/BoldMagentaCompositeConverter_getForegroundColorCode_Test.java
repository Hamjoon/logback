package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.MAGENTA_FG;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.Optional;
import java.util.stream.Stream;

class BoldMagentaCompositeConverter_getForegroundColorCode_Test {

    private BoldMagentaCompositeConverter<Object> converter;

    /**
     * Simple user‑defined class used only for the mock‑event test case.
     */
    static class CustomEvent {
        // No fields or methods – the converter ignores everything.
    }

    /**
     * Dummy interface to demonstrate Mockito‑based proxy creation.
     */
    interface Event {
        // No contract needed for this test.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new BoldMagentaCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        converter = null;
    }

    /**
     * Supplies a stream of arguments covering all cases described in the
     * supplied JSON test matrix.
     */
    static Stream<Arguments> eventProvider() {
        return Stream.of(// null event
        Arguments.of(null, "null event"), // plain Object
        Arguments.of(new Object(), "plain Object event"), // Integer (autoboxed)
        Arguments.of(Integer.valueOf(123), "Integer event"), // String
        Arguments.of("sample string", "String event"), // User‑defined class instance
        Arguments.of(new CustomEvent(), "CustomEvent instance"), // Primitive array (int[])
        Arguments.of(new int[] { 1, 2, 3 }, "int[] array event"), // Optional.empty()
        Arguments.of(Optional.empty(), "Optional.empty event"), // Mockito mock of an arbitrary type
        Arguments.of(Mockito.mock(Event.class), "Mockito mock of Event"));
    }

    @Test
    void getForegroundColorCode_returnsBoldMagenta() {
        // GIVEN
        // the event is not used by the method
        Object dummyEvent = new Object();
        // WHEN
        String result = converter.getForegroundColorCode(dummyEvent);
        // THEN
        String expected = BOLD + MAGENTA_FG;
        assertEquals(expected, result, "The foreground color code should be the ANSI sequence for bold magenta");
    }

    @Test
    void getForegroundColorCode_acceptsNullEvent() {
        // GIVEN
        // method should handle null safely
        Object nullEvent = null;
        // WHEN
        String result = converter.getForegroundColorCode(nullEvent);
        // THEN
        assertEquals(BOLD + MAGENTA_FG, result, "Even with a null event the method must return the bold magenta ANSI code");
    }

    /**
     * Parameterised test that feeds the method with many different kinds of
     * objects (including mocks) and asserts that the returned value is always
     * {@code BOLD + MAGENTA_FG}.
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_returnsBoldMagenta_forVariousEvents(Object event, String description) {
        // WHEN
        String result = converter.getForegroundColorCode(event);
        // THEN
        assertEquals(BOLD + MAGENTA_FG, result, "Expected bold magenta ANSI code for " + description);
    }
}
