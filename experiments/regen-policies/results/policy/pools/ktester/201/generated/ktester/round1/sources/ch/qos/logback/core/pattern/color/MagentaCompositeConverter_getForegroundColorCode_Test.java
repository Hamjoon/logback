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

@ExtendWith(MockitoExtension.class)
class MagentaCompositeConverter_getForegroundColorCode_Test {

    private MagentaCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh instance before each test
        converter = new MagentaCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the instance reference
        converter = null;
    }

    /**
     * Supplies the different event values together with a description for each
     * test case. The expected result is always the same constant, so it is not
     * part of the argument list.
     *
     * @return a stream of {@link Arguments} for the parameterized test
     */
    private static Stream<Arguments> provideEvents() {
        return Stream.of(// Null event
        arguments((Object) null, "When the event is null, the method should still return the magenta foreground ANSI code."), // Non‑null String event
        arguments("sample log message", "When a non‑null String event is supplied, the method must return the magenta foreground ANSI code."), // Arbitrary Object event
        arguments(new Object(), "When an arbitrary object is passed as the event, the method should still return the magenta foreground ANSI code."));
    }

    @Test
    void getForegroundColorCode_returnsMagentaConstant_forNonNullEvent() {
        // given
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(ANSIConstants.MAGENTA_FG, result, "The foreground color code should be the magenta ANSI constant");
    }

    @Test
    void getForegroundColorCode_returnsMagentaConstant_forNullEvent() {
        // given
        Object nullEvent = null;
        // when
        String result = converter.getForegroundColorCode(nullEvent);
        // then
        assertEquals(ANSIConstants.MAGENTA_FG, result, "The foreground color code should be the magenta ANSI constant even for a null event");
    }

    /**
     * Parameterized test covering all defined scenarios:
     * <ul>
     *   <li>event is {@code null}</li>
     *   <li>event is a non‑null {@link String}</li>
     *   <li>event is an arbitrary {@link Object}</li>
     * </ul>
     *
     * <p>Each case asserts that the returned colour code equals
     * {@link ANSIConstants#MAGENTA_FG}.</p>
     *
     * @param event       the event supplied to the method under test
     * @param description a human‑readable description used as the test name
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideEvents")
    void getForegroundColorCode_returnsMagentaConstant(Object event, String description) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(ANSIConstants.MAGENTA_FG, result, "The foreground color code should be the magenta ANSI constant");
    }
}
