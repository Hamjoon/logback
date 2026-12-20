package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MagentaCompositeConverter_getForegroundColorCode_Test {

    private MagentaCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        converter = new MagentaCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        converter = null;
    }

    private static Stream<Arguments> nonNullEventProvider() {
        return Stream.of(// String event
        Arguments.of("sample log event"), // Integer event
        Arguments.of(12345));
    }

    private static Stream<Arguments> diverseEventProvider() {
        return Stream.of(// Boolean
        Arguments.of(true), // java.util.Date
        Arguments.of(new Date()), // int array
        Arguments.of(new int[] { 1, 2, 3 }), // Empty List
        Arguments.of(Collections.emptyList()), // Generic Object
        Arguments.of(new Object()));
    }

    @Test
    void getForegroundColorCode_returnsMagentaConstant() {
        // given
        // the event is irrelevant for this implementation
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(ANSIConstants.MAGENTA_FG, result, "MagentaCompositeConverter should return the magenta ANSI foreground code");
    }

    @Test
    void getForegroundColorCode_handlesNullEvent() {
        // given
        // method should safely ignore the argument
        Object nullEvent = null;
        // when
        String result = converter.getForegroundColorCode(nullEvent);
        // then
        assertEquals(ANSIConstants.MAGENTA_FG, result, "MagentaCompositeConverter should return the magenta ANSI foreground code even when the event is null");
    }

    /* --------------------------------------------------------------
     * Group: Return constant for any non‑null event
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "Non‑null event [{index}] => {0}")
    @MethodSource("nonNullEventProvider")
    void getForegroundColorCode_returnsMagenta_forNonNullEvents(Object event) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.MAGENTA_FG, result, "MagentaCompositeConverter should always return the magenta ANSI code for non‑null events");
    }

    /* --------------------------------------------------------------
     * Group: Return constant for null event
     * -------------------------------------------------------------- */
    @Test
    void getForegroundColorCode_returnsMagenta_forNullEvent() {
        // given
        Object nullEvent = null;
        // when
        String result = converter.getForegroundColorCode(nullEvent);
        // then
        assertEquals(ANSIConstants.MAGENTA_FG, result, "MagentaCompositeConverter should return the magenta ANSI code even when the event is null");
    }

    /* --------------------------------------------------------------
     * Group: Return constant for diverse event types
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "Diverse event [{index}] => {0}")
    @MethodSource("diverseEventProvider")
    void getForegroundColorCode_returnsMagenta_forDiverseEvents(Object event) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.MAGENTA_FG, result, "MagentaCompositeConverter must return the magenta ANSI code for any event type");
    }
}
