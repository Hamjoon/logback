package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

class BlueCompositeConverter_getForegroundColorCode_Test {

    private BlueCompositeConverter<Object> converter;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        converter = new BlueCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        converter = null;
    }

    /**
     * Supplies the different event instances used by the parameterized test.
     *
     * @return a stream of {@link Arguments} where each argument consists of an event
     *         object and the expected ANSI blue foreground constant.
     */
    static Stream<Arguments> eventProvider() {
        // Mock log event represented as a simple map (mirroring the JSON example).
        Map<String, Object> mockLogEvent = new HashMap<>();
        mockLogEvent.put("timestamp", "2023-01-01T12:00:00Z");
        mockLogEvent.put("level", "INFO");
        mockLogEvent.put("message", "Test log message");
        return Stream.of(// null event
        Arguments.of(null, ANSIConstants.BLUE_FG), // plain String event
        Arguments.of("simple string event", ANSIConstants.BLUE_FG), // Integer event
        Arguments.of(42, ANSIConstants.BLUE_FG), // generic empty Object
        Arguments.of(new Object(), ANSIConstants.BLUE_FG), // mock log event map
        Arguments.of(mockLogEvent, ANSIConstants.BLUE_FG));
    }

    @Test
    @DisplayName("getForegroundColorCode should always return the blue ANSI code")
    void getForegroundColorCode_returnsBlueConstant() {
        // given
        Object dummyEvent = new Object();
        // when
        String result = converter.getForegroundColorCode(dummyEvent);
        // then
        assertEquals(ANSIConstants.BLUE_FG, result, "The foreground color code must be the blue ANSI constant");
    }

    @Test
    @DisplayName("getForegroundColorCode should return blue ANSI code even for null event")
    void getForegroundColorCode_withNullEvent_returnsBlueConstant() {
        // when
        String result = converter.getForegroundColorCode(null);
        // then
        assertEquals(ANSIConstants.BLUE_FG, result, "Even when the event is null, the method must return the blue ANSI constant");
    }

    /**
     * Parameterized test that drives the method with a range of event types
     * (null, String, Integer, generic Object, and a mock log‑event map) and
     * asserts that the returned value is always the blue ANSI code.
     */
    @ParameterizedTest(name = "[{index}] event={0}")
    @MethodSource("eventProvider")
    @DisplayName("getForegroundColorCode must return BLUE_FG for any event")
    void getForegroundColorCode_returnsBlueForVariousEvents(Object event, String expected) {
        // when
        String result = converter.getForegroundColorCode(event);
        // then
        assertEquals(expected, result, "The method should always return the blue ANSI code regardless of the event");
    }
}
