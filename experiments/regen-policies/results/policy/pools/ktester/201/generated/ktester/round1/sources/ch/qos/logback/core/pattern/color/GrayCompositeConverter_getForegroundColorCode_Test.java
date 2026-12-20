import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.pattern.color.GrayCompositeConverter;

@ExtendWith(MockitoExtension.class)
class GrayCompositeConverter_getForegroundColorCode_Test {

    private GrayCompositeConverter<Object> converter;

    /**
     * Simple user‑defined event class used in one of the test cases.
     */
    static class CustomEvent {

        String message;

        long timestamp;

        CustomEvent(String message, long timestamp) {
            this.message = message;
            this.timestamp = timestamp;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new GrayCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup the instance reference
        converter = null;
    }

    /**
     * Supplies the different {@code event} values together with the expected
     * ANSI sequence. The expected value is the literal escape sequence
     * {@code "\u001b[1m\u001b[30m"} which equals {@code BOLD + BLACK_FG}.
     */
    private static Stream<Arguments> provideEvents() {
        // Expected ANSI code (bold + black foreground)
        String expectedAnsi = BOLD + BLACK_FG;
        return Stream.of(Arguments.of(null, expectedAnsi), Arguments.of("simple string event", expectedAnsi), Arguments.of(12345, expectedAnsi), Arguments.of(new CustomEvent("test", 0L), expectedAnsi));
    }

//     @Test
//     void getForegroundColorCode_returnsBoldBlackForeground() {
//         // given
//         // the event is irrelevant for this implementation
//         Object dummyEvent = new Object();
//         // when
//         String result = converter.getForegroundColorCode(dummyEvent);
//         // then
//         assertEquals(BOLD + BLACK_FG, result, "GrayCompositeConverter should wrap output in bold black ANSI codes");
//     }

    /**
     * A non‑parameterized sanity check mirroring the original single test.
     * It ensures that the test class still compiles and runs even if the
     * parameterized test is disabled.
     */
//     @Test
//     void getForegroundColorCode_returnsBoldBlackForeground_SingleCase() {
//         // given
//         // the event is irrelevant for this implementation
//         Object dummyEvent = new Object();
//         // when
//         String result = converter.getForegroundColorCode(dummyEvent);
//         // then
//         assertEquals(BOLD + BLACK_FG, result, "GrayCompositeConverter should wrap output in bold black ANSI codes");
//     }
}