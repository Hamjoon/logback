package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BLUE_FG;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class BoldBlueCompositeConverter_getForegroundColorCode_Test {

    private TestableBoldBlueCompositeConverter<Object> converter;

    /**
     * A concrete subclass that exposes the protected method for testing.
     */
    private static class TestableBoldBlueCompositeConverter<E> extends BoldBlueCompositeConverter<E> {

        String callGetForegroundColorCode(E event) {
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Simple user‑defined event class used in one of the test cases.
     */
    private static class CustomEvent {

        private final String payload;

        CustomEvent(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "CustomEvent{" + payload + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        converter = new TestableBoldBlueCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance references.
        converter = null;
    }

    /**
     * Supplies the different event instances described in the JSON test cases.
     */
    private static Stream<Arguments> eventProvider() {
        // Event that throws from toString – should never be invoked.
        Object throwingToString = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("Should not be called");
            }
        };
        return Stream.of(// null event
        Arguments.of((Object) null), // String event
        Arguments.of("sample event"), // Plain Object
        Arguments.of(new Object()), // Integer event
        Arguments.of(Integer.valueOf(42)), // Primitive array
        Arguments.of(new int[] { 1, 2, 3 }), // Empty List
        Arguments.of(Collections.emptyList()), // Custom user‑defined event
        Arguments.of(new CustomEvent("test")), // Object with a toString that throws
        Arguments.of(throwingToString));
    }

    @Test
    void getForegroundColorCode_returnsBoldBlue() {
        // given
        // the event is irrelevant for this implementation
        Object dummyEvent = new Object();
        // when
        String result = converter.callGetForegroundColorCode(dummyEvent);
        // then
        assertEquals(BOLD + BLUE_FG, result, "The foreground color code should be the concatenation of BOLD and BLUE_FG constants.");
    }

    /**
     * Parameterized test that feeds a variety of event objects (including {@code null})
     * to {@code getForegroundColorCode} and asserts that the returned ANSI code is
     * always {@code BOLD + BLUE_FG}.
     */
    @ParameterizedTest(name = "{index}: event = {0}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_returnsBoldBlue_forVariousEvents(Object event) {
        // when
        String result = converter.callGetForegroundColorCode(event);
        // then
        assertEquals(BOLD + BLUE_FG, result, "Regardless of the event argument, the method must return the bold‑blue ANSI sequence.");
    }

    /**
     * Verifies idempotence for repeated {@code null} inputs.
     * The method should consistently return the same ANSI code on successive calls.
     */
    @Test
    void getForegroundColorCode_nullInput_isIdempotent() {
        // first call with null
        String first = converter.callGetForegroundColorCode(null);
        // second call with null
        String second = converter.callGetForegroundColorCode(null);
        assertEquals(BOLD + BLUE_FG, first, "First call with null should return bold‑blue ANSI sequence.");
        assertEquals(BOLD + BLUE_FG, second, "Second call with null should return the same bold‑blue ANSI sequence.");
        assertSame(first, second, "Both calls should return equal strings (same content).");
    }
}