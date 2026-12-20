import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import java.util.ArrayList;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.spi.DeferredProcessingAware;
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import ch.qos.logback.core.pattern.color.BoldMagentaCompositeConverter;

@ExtendWith(MockitoExtension.class)
class BoldMagentaCompositeConverter_getForegroundColorCode_Test {

    private BoldMagentaCompositeConverter<Object> converter;

    /**
     * Simple custom class used in one of the test cases.
     */
    static class DummyEvent {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test.
        converter = new BoldMagentaCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing specific to clean up after each test.
        converter = null;
    }

    /**
     * Supplies the test data defined in the JSON specification.
     */
    private static Stream<Arguments> eventProvider() {
        return Stream.of(Arguments.of(null, "When the event argument is null, the method should still return the ANSI escape sequence for bold magenta."), Arguments.of(new Object(), "When the event argument is a generic Object, the method must ignore the argument and return the same bold magenta ANSI code."), Arguments.of(mock(DeferredProcessingAware.class), "When the event argument is a mock of a typical logging event, the method should still return the constant bold magenta code."), Arguments.of("SampleString", "When the event argument is a String, the method must ignore the argument and still return the bold magenta ANSI code."), Arguments.of(Integer.valueOf(123), "When the event argument is an Integer, the method should return the constant bold magenta code unchanged."), Arguments.of(new ArrayList<>(), "When the event argument is a collection (ArrayList), the method must still return the same bold magenta ANSI sequence."), Arguments.of(mock(Runnable.class), "When the event argument is a mock of an unrelated interface (Runnable), the method should ignore it and return the bold magenta code."), Arguments.of(((Runnable) (() -> {
        })), "When the event argument is a lambda expression implementing Runnable, the method must still return the constant bold magenta ANSI code."), Arguments.of(new DummyEvent(), "When the event argument is an instance of a custom class (DummyEvent), the method should ignore the type and return the bold magenta ANSI sequence."), Arguments.of(new Object[] { null, "text" }, "When the event argument is an array containing mixed values, the method must still return the same bold magenta code."));
    }

//     @Test
//     void getForegroundColorCode_returnsBoldMagentaEscapeCode() {
//         // given
//         Object dummyEvent = new Object();
//         // when
//         String result = converter.getForegroundColorCode(dummyEvent);
//         // then
//         assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, result, "The foreground color code should be the concatenation of BOLD and MAGENTA_FG constants");
//     }

    /**
     * Parameterized test that supplies a wide variety of {@code event} objects.
     * For each input the method must return the same bold‑magenta ANSI code.
     */
//     @ParameterizedTest(name = "{index}: {1}")
//     @MethodSource("eventProvider")
//     void getForegroundColorCode_returnsBoldMagentaRegardlessOfEvent(Object event, String description) {
//         // when
//         String result = converter.getForegroundColorCode(event);
//         // then
//         assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, result, "The foreground color code should always be the concatenation of BOLD and MAGENTA_FG");
//     }

    /**
     * Verifies that invoking the method multiple times with {@code null}
     * yields a deterministic result.
     */
//     @Test
//     void getForegroundColorCode_multipleNullInvocationsAreDeterministic() {
//         // first call
//         String first = converter.getForegroundColorCode(null);
//         // second call
//         String second = converter.getForegroundColorCode(null);
//         assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, first, "First invocation with null should return the bold magenta code");
//         assertEquals(ANSIConstants.BOLD + ANSIConstants.MAGENTA_FG, second, "Second invocation with null should return the same bold magenta code");
//         assertEquals(first, second, "Results of consecutive calls with null must be identical");
//     }
}