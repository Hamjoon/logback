package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class WhiteCompositeConverter_getForegroundColorCode_Test {

    private WhiteCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the converter before each test
        converter = new WhiteCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up instance reference
        converter = null;
    }

    /**
     * Supplies the test data for {@link #getForegroundColorCode_variousEvents(Object, String)}.
     */
    private static Stream<Arguments> provideEventAndExpected() {
        return Stream.of(// The expected value is the same constant defined in ANSIConstants
        Arguments.of("sampleString", ANSIConstants.WHITE_FG), Arguments.of(123, ANSIConstants.WHITE_FG), Arguments.of(true, ANSIConstants.WHITE_FG), Arguments.of(null, ANSIConstants.WHITE_FG));
    }

    @Test
    void getForegroundColorCode_returnsWhiteForegroundConstant() {
        // Given
        // the event is irrelevant for this implementation
        Object mockEvent = new Object();
        // When
        String result = converter.getForegroundColorCode(mockEvent);
        // Then
        assertEquals(ANSIConstants.WHITE_FG, result, "The foreground color code should be the white ANSI constant");
    }

    @Test
    void getForegroundColorCode_ignoresNullEvent() {
        // When
        String result = converter.getForegroundColorCode(null);
        // Then
        assertEquals(ANSIConstants.WHITE_FG, result, "Even when the event is null, the method should return the white ANSI constant");
    }

    /**
     * Parameterized test that covers the four JSON‑specified cases:
     * <ul>
     *   <li>String event</li>
     *   <li>Integer event</li>
     *   <li>Boolean event</li>
     *   <li>null event</li>
     * </ul>
     * All inputs should yield the same white foreground ANSI code.
     */
    @ParameterizedTest(name = "[{index}] event={0} → expected={1}")
    @MethodSource("provideEventAndExpected")
    void getForegroundColorCode_variousEvents(Object event, String expected) {
        // When
        String actual = converter.getForegroundColorCode(event);
        // Then
        assertEquals(expected, actual, () -> "For event [" + event + "] the method should return the white ANSI constant");
    }
}
