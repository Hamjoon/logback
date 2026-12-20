package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BoldRedCompositeConverter_getForegroundColorCode_Test {

    private BoldRedCompositeConverter<Object> converter;

    /**
     * Simple holder for a single test case. Using a dedicated class makes the
     * parameterized test more readable and extensible.
     */
    private static class TestCase {

        final Object event;

        final String expected;

        final String description;

        TestCase(Object event, String expected, String description) {
            this.event = event;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            // JUnit uses this for the test name when no explicit name is given
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new BoldRedCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        converter = null;
    }

    /**
     * Provides a stream of test arguments representing the different {@code event}
     * values described in the JSON test case definition.
     *
     * @return a stream of {@link TestCase} objects
     */
    private static Stream<TestCase> eventProvider() {
        return Stream.of(// case: null event
        new TestCase(null, BOLD + RED_FG, "Pass a null event. The method should still return the ANSI escape sequence for bold red."), // case: non‑null event (any object)
        new TestCase(new Object(), BOLD + RED_FG, "Pass a non‑null event. The implementation ignores the argument and must return the same bold red ANSI code."));
    }

    @Test
    void shouldReturnBoldRedForegroundColorCode() {
        // given
        // the event is irrelevant for this implementation
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(BOLD + RED_FG, result, "The foreground color code should be the ANSI bold code followed by the red foreground code.");
    }

    @Test
    void shouldReturnSameCodeForNullEvent() {
        // given
        // (null event)
        // when
        String result = converter.getForegroundColorCode(null);
        // then
        assertEquals(BOLD + RED_FG, result, "The method should ignore the event argument and always return the same code.");
    }

    @ParameterizedTest(name = "[{index}] {0.description}")
    @MethodSource("eventProvider")
    void shouldAlwaysReturnBoldRedForegroundColorCode(TestCase tc) {
        // given – the event is already part of the test case (tc.event)
        // when
        String result = converter.getForegroundColorCode(tc.event);
        // then
        assertEquals(tc.expected, result, () -> "Expected the ANSI bold‑red code but got a different value. Description: " + tc.description);
    }
}