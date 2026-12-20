package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.MAGENTA_FG;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BoldMagentaCompositeConverter_getForegroundColorCode_Test {

    private BoldMagentaCompositeConverter<Object> converter;

    /**
     * Minimal custom event class used only for the purpose of this test.
     */
    private static class CustomEvent {

        private final String payload;

        CustomEvent(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "CustomEvent{" + "payload='" + payload + '\'' + '}';
        }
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
     * Supplies the different event instances described in the test‑case JSON.
     *
     * @return a stream of {@link Arguments} where each argument is a single event object.
     */
    static Stream<Arguments> eventProvider() {
        return Stream.of(// null event
        Arguments.of((Object) null), // a simple String
        Arguments.of("simple string"), // a generic Object instance
        Arguments.of(new Object()), // an Integer wrapper
        Arguments.of(Integer.valueOf(42)), // an array of primitive ints
        Arguments.of(new int[] { 1, 2, 3 }), // an empty List
        Arguments.of(Collections.emptyList()), // a user‑defined custom event
        Arguments.of(new CustomEvent("test")), // a lambda implementing Runnable
        Arguments.of((Runnable) () -> {
        }));
    }

    @Test
    void getForegroundColorCode_returnsBoldMagenta() {
        // Given – the converter is already instantiated (setupBeforeEach)
        // When – we request the foreground color code (event is irrelevant)
        String result = converter.getForegroundColorCode(null);
        // Then – the result must be the concatenation of BOLD and MAGENTA_FG
        assertEquals(BOLD + MAGENTA_FG, result, "The foreground color code should be BOLD + MAGENTA_FG");
    }

    /**
     * Parameterized test that supplies a wide range of {@code event} objects.
     * The expected result is always the concatenation of {@link ANSIConstants#BOLD}
     * and {@link ANSIConstants#MAGENTA_FG}.
     *
     * @param event the input supplied to {@code getForegroundColorCode}
     */
    @ParameterizedTest(name = "[{index}] event = {0}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_returnsBoldMagenta_forVariousEvents(Object event) {
        // When – invoke the method under test with the supplied event.
        String result = converter.getForegroundColorCode(event);
        // Then – the result must be the constant ANSI sequence.
        assertEquals(BOLD + MAGENTA_FG, result, () -> "Expected BOLD+MAGENTA_FG regardless of event, but got: " + result);
    }
}