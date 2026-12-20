package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
// BOLD, RED_FG
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
// Added static import for Mockito.mock()
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class BoldRedCompositeConverter_getForegroundColorCode_Test {

    /**
     * Simple user‑defined event class used in one of the test cases.
     */
    static class CustomEvent {

        private final String name;

        CustomEvent(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return "CustomEvent{name='" + name + "'}";
        }
    }

    /**
     * Supplies a diverse set of event objects matching the JSON test cases.
     */
    static Stream<Arguments> eventProvider() {
        // 1. Non‑null String event
        Object stringEvent = "sample event";
        // 2. Null event
        Object nullEvent = null;
        // 3. Integer event
        Object integerEvent = 123;
        // 4. Generic Object event
        Object genericObjectEvent = new Object();
        // 5. User‑defined CustomEvent
        Object customEvent = new CustomEvent("test");
        // 6. Collection event
        Object collectionEvent = Arrays.asList("a", "b", "c");
        // 7. Lambda that would throw if invoked (but should never be invoked)
        Object throwingLambda = (Runnable) () -> {
            throw new RuntimeException("should not be called");
        };
        // 8. Mockito mock that throws on any method call
        Object throwingMock = mock(Object.class, invocation -> {
            throw new RuntimeException("unexpected");
        });
        return Stream.of(arguments(stringEvent), arguments(nullEvent), arguments(integerEvent), arguments(genericObjectEvent), arguments(customEvent), arguments(collectionEvent), arguments(throwingLambda), arguments(throwingMock));
    }

    @Test
    void getForegroundColorCode_returnsBoldRedCode() {
        // given
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        // the event is not used by the method
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(BOLD + RED_FG, result, "The foreground color code should be the concatenation of BOLD and RED_FG ANSI constants.");
    }

    /**
     * Parameterized test that verifies the method always returns the bold‑red ANSI
     * escape sequence regardless of the supplied event (including null, primitives,
     * collections, lambdas, mocks, and user‑defined types).
     */
    @ParameterizedTest(name = "{index}: event={0}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_alwaysReturnsBoldRed(Object event) {
        // given
        BoldRedCompositeConverter<Object> converter = new BoldRedCompositeConverter<>();
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(BOLD + RED_FG, result, "Regardless of the event value, the method must return BOLD + RED_FG.");
    }
}
