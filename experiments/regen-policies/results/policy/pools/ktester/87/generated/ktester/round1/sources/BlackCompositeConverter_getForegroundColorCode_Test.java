package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BlackCompositeConverter_getForegroundColorCode_Test {

    private BlackCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        converter = new BlackCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the instance
        converter = null;
    }

    /**
     * Supplies the test data described in the JSON test cases:
     * <ul>
     *   <li>non‑null generic Object</li>
     *   <li>null reference</li>
     *   <li>String instance (or any other concrete type)</li>
     * </ul>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> eventProvider() {
        return Stream.of(// case: non‑null generic event object
        Arguments.of(new Object()), // case: null event
        Arguments.of((Object) null), // case: String event (any concrete type)
        Arguments.of("sample log message"));
    }

    @Test
    void getForegroundColorCode_returnsBlackAnsiCode() {
        // given
        // the event is not used by the implementation
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(ANSIConstants.BLACK_FG, result, "The foreground color code should be the ANSI black foreground constant");
    }

    /**
     * Parameterized test that supplies different kinds of events (including {@code null})
     * and asserts that the method always returns the black ANSI foreground code.
     */
    @ParameterizedTest(name = "{index}: event={0} => expected=BLACK_FG")
    @MethodSource("eventProvider")
    void getForegroundColorCode_returnsBlackAnsiCode_forVariousEvents(Object event) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.BLACK_FG, result, "The foreground color code should always be the ANSI black foreground constant");
    }
}