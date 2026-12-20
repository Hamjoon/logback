package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static ch.qos.logback.core.pattern.color.ANSIConstants.BOLD;
import static ch.qos.logback.core.pattern.color.ANSIConstants.CYAN_FG;

@ExtendWith(MockitoExtension.class)
class BoldCyanCompositeConverter_getForegroundColorCode_Test {

    private BoldCyanCompositeConverter<Object> converter;

    /**
     * Simple custom POJO used to verify that the converter ignores the
     * actual content of the event object.
     */
    private static class CustomEvent {

        private final String customField;

        CustomEvent(String customField) {
            this.customField = customField;
        }

        public String getCustomField() {
            return customField;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        converter = new BoldCyanCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        converter = null;
    }

    /**
     * Supplies a stream of arguments for {@link #testGetForegroundColorCode(Object, String)}.
     * Each argument consists of an event instance and a textual description.
     *
     * @return stream of test arguments
     */
    private static Stream<Arguments> provideEvents() {
        return Stream.of(arguments(null, "When the event is null, the method should still return the bold cyan ANSI code."), arguments("simpleString", "When the event is a plain String, the returned ANSI code must be unchanged."), arguments(new Object(), "When the event is a generic Object, the method should still return the bold cyan code."), arguments(new CustomEvent("value"), "When the event is a custom POJO, the method must ignore its content and return the constant ANSI sequence."));
    }

    @Test
    void getForegroundColorCode_returnsBoldCyan() {
        // given: an event (the implementation does not use it, so null is fine)
        Object event = null;
        // when: the method under test is invoked
        String result = converter.getForegroundColorCode(event);
        // then: it should return the concatenation of BOLD and CYAN_FG ANSI codes
        assertEquals(BOLD + CYAN_FG, result, "The foreground color code should be bold cyan (BOLD + CYAN_FG).");
    }

    /**
     * Parameterized test that checks the returned ANSI code for several
     * different event inputs.  The expected value is always the concatenation
     * of {@link ANSIConstants#BOLD} and {@link ANSIConstants#CYAN_FG}.
     *
     * @param event       the event object supplied to the method (may be {@code null})
     * @param description a short description used as the display name of the test case
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideEvents")
    void testGetForegroundColorCode(Object event, String description) {
        // when: invoke the method under test
        String result = converter.getForegroundColorCode(event);
        // then: the result must be the bold‑cyan ANSI sequence
        assertEquals(BOLD + CYAN_FG, result, () -> "Failed for case: " + description);
    }
}
