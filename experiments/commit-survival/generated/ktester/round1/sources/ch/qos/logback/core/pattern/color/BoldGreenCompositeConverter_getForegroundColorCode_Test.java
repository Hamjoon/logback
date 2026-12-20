package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.pattern.color.ANSIConstants;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BoldGreenCompositeConverter_getForegroundColorCode_Test {

    private TestableBoldGreenCompositeConverter<Object> converter;

    /**
     * Test‑specific subclass that makes the protected method public.
     */
    private static class TestableBoldGreenCompositeConverter<E> extends BoldGreenCompositeConverter<E> {

        @Override
        public String getForegroundColorCode(E event) {
            // simply delegate to the protected implementation in the super‑class
            return super.getForegroundColorCode(event);
        }
    }

    /**
     * Simple domain‑specific event used in one of the test cases.
     */
    private static class SampleEvent {

        private final String message;

        SampleEvent(String message) {
            this.message = message;
        }
    }

    /**
     * User‑defined event with extra fields, also used in a test case.
     */
    private static class CustomEvent {

        private final String msg;

        private final int code;

        CustomEvent(String msg, int code) {
            this.msg = msg;
            this.code = code;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        converter = new TestableBoldGreenCompositeConverter<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test at the moment.
        converter = null;
    }

    /**
     * Supplies all event variations required by the JSON test specification.
     */
    private static Stream<Arguments> eventProvider() {
        // Mock that throws on any method invocation – ensures the converter does not touch the mock.
        Object throwingMock = mock(Object.class, invocation -> {
            throw new RuntimeException("unexpected");
        });
        return Stream.of(// Null event
        Arguments.of((Object) null), // Generic Object instances
        Arguments.of(new Object()), // second call with a different instance
        Arguments.of(new Object()), // Domain‑specific event
        Arguments.of(new SampleEvent("test message")), // Primitive wrapper
        Arguments.of(Integer.valueOf(123)), // String instance
        Arguments.of("sample string"), // Primitive array
        Arguments.of(new int[] { 1, 2, 3 }), // Empty collection
        Arguments.of(Collections.emptyList()), // User‑defined event with extra fields
        Arguments.of(new CustomEvent("msg", 42)), // Misbehaving mock
        Arguments.of(throwingMock));
    }

    @Test
    void getForegroundColorCode_returnsBoldGreenEscapeSequence() {
        // GIVEN
        // the implementation does not use the event
        Object dummyEvent = null;
        // WHEN
        String result = converter.getForegroundColorCode(dummyEvent);
        // THEN
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        assertEquals(expected, result, "BoldGreenCompositeConverter should return the concatenation of BOLD and GREEN_FG ANSI codes");
    }

    /**
     * Parameterized test that feeds a wide variety of event objects (including null,
     * primitives, collections, user‑defined types and a misbehaving mock) and asserts
     * that the converter always returns the same bold‑green ANSI escape sequence.
     */
    @ParameterizedTest(name = "{index}: event = {0}")
    @MethodSource("eventProvider")
    void getForegroundColorCode_ignoresEventPayload(Object event) {
        // WHEN
        String result = converter.getForegroundColorCode(event);
        // THEN
        String expected = ANSIConstants.BOLD + ANSIConstants.GREEN_FG;
        assertEquals(expected, result, "Regardless of the supplied event, the converter must return BOLD + GREEN_FG");
    }
}