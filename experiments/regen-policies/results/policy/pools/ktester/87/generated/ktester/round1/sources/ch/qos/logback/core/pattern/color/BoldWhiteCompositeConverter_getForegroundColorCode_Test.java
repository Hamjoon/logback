package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BoldWhiteCompositeConverter_getForegroundColorCode_Test {

    private BoldWhiteCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new BoldWhiteCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required
        converter = null;
    }

    /**
     * Supplies the different event objects required by the parameterised test.
     *
     * @return a stream of arguments: description + event instance
     */
    private static Stream<Arguments> eventProvider() {
        // A plain Object instance
        Object plainObject = new Object();
        // A Mockito mock (any type works because the generic type is Object)
        Object mockLogEvent = org.mockito.Mockito.mock(Object.class);
        return Stream.of(arguments("null event", null), arguments("generic non‑null Object event", plainObject), arguments("mock log event instance", mockLogEvent));
    }

//     @Test
//     @DisplayName("getForegroundColorCode should return bold white ANSI code")
//     void testGetForegroundColorCode_returnsBoldWhite() {
//         // When: invoke the method with the supplied event (which may be null)
//         String result = converter.getForegroundColorCode(event);
//         // Then: the result must be the constant ANSI code for bold white
//         assertEquals(BOLD + WHITE_FG, result, "The foreground color code should be the concatenation of BOLD and WHITE_FG constants");
//     }

    @Test
    @DisplayName("getForegroundColorCode should handle null event")
    void testGetForegroundColorCode_withNullEvent() {
        // when
        String result = converter.getForegroundColorCode(null);
        // then
        assertEquals(BOLD + WHITE_FG, result, "Even when the event is null, the method should return the bold white ANSI code");
    }
}