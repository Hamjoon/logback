package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.ArrayList;
import java.util.Date;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BlueCompositeConverter_getForegroundColorCode_Test {

    private BlueCompositeConverter<Object> converter;

    /**
     * A minimal user‑defined event class used only for test purposes.
     */
    private static class CustomEvent {

        private final String name;

        CustomEvent(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "CustomEvent{name='" + name + "'}";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        converter = new BlueCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup instance reference
        converter = null;
    }

    private static Stream<Arguments> basicEventProvider() {
        return Stream.of(arguments("String event", "sample string event"), arguments("null event", null), arguments("Date event", new Date()), arguments("generic Object event", new Object()));
    }

    private static Stream<Arguments> additionalEventProvider() {
        return Stream.of(arguments("Integer event", Integer.valueOf(42)), arguments("Boolean event", Boolean.TRUE), arguments("int[] array event", new int[] { 1, 2, 3 }), arguments("ArrayList event", new ArrayList<>()), arguments("CustomEvent instance", new CustomEvent("test")));
    }

    @Test
    void getForegroundColorCode_returnsBlueAnsiCode() {
        // given
        // the event is irrelevant for this implementation
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(ANSIConstants.BLUE_FG, result, "The foreground color code should be the ANSI blue constant");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicEventProvider")
    void getForegroundColorCode_basicEvents(String description, Object event) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.BLUE_FG, result, () -> "Failed for case: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalEventProvider")
    void getForegroundColorCode_additionalEvents(String description, Object event) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.BLUE_FG, result, () -> "Failed for case: " + description);
    }
}