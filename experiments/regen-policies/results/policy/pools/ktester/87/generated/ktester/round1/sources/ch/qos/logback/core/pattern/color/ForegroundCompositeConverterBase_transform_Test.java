package ch.qos.logback.core.pattern.color;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static ch.qos.logback.core.pattern.color.ANSIConstants.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ForegroundCompositeConverterBase_transform_Test {

    private TestConverter converter;

    /**
     * Simple concrete implementation used only for normal‑behaviour tests.
     */
    private static class TestConverter extends ForegroundCompositeConverterBase<Object> {

        private final String colourCode;

        TestConverter(String colourCode) {
            this.colourCode = colourCode;
        }

        @Override
        protected String getForegroundColorCode(Object event) {
            // The event is not used for this test – we simply return the supplied colour code.
            return colourCode;
        }
    }

    /**
     * Subclass that dereferences the event, causing a NPE when the event is null.
     */
    private static class NpeThrowingConverter extends ForegroundCompositeConverterBase<Object> {

        @Override
        protected String getForegroundColorCode(Object event) {
            // Intentional dereference to provoke NullPointerException for a null event.
            // will throw NPE if event == null
            return event.toString();
        }
    }

    /**
     * Subclass that validates the event and throws IllegalArgumentException for an invalid value.
     */
    private static class IllegalArgThrowingConverter extends ForegroundCompositeConverterBase<String> {

        @Override
        protected String getForegroundColorCode(String event) {
            if ("INVALID_EVENT".equals(event)) {
                throw new IllegalArgumentException("Invalid event supplied");
            }
            // Return a dummy colour code for any other (valid) event.
            // green
            return "32";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a known colour code (e.g., red = "31") so the expected string can be built deterministically.
        converter = new TestConverter("31");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        converter = null;
    }

    @Test
    void transform_shouldWrapInputWithAnsiCodes_andResetToDefault() {
        // given
        // the event is irrelevant for this test
        Object dummyEvent = new Object();
        String input = "sample message";
        // when
        String result = converter.transform(dummyEvent, input);
        // then
        // Build the expected string using the same constants the production code uses.
        String expected = new StringBuilder().append(// start escape
        ESC_START).append(// colour code supplied by the test subclass
        "31").append(// end escape
        ESC_END).append(// original message
        input).append(// start of reset sequence
        ESC_START).append(// reset code
        RESET).append(// default foreground colour
        DEFAULT_FG).append(// end of reset sequence
        ESC_END).toString();
        assertEquals(expected, result);
    }

    @Test
    void transform_withEmptyInput_shouldStillAppendResetSequence() {
        // given
        // null is acceptable – the colour code does not depend on it
        Object dummyEvent = null;
        String input = "";
        // when
        String result = converter.transform(dummyEvent, input);
        // then
        String expected = new StringBuilder().append(ESC_START).append("31").append(ESC_END).append(input).append(ESC_START).append(RESET).append(DEFAULT_FG).append(ESC_END).toString();
        assertEquals(expected, result);
    }

    @Test
    void testTransform_NullEvent_ThrowsNullPointerException() {
        // given
        NpeThrowingConverter npeConverter = new NpeThrowingConverter();
        Object nullEvent = null;
        String input = "sample text";
        // when / then
        assertThrows(NullPointerException.class, () -> npeConverter.transform(nullEvent, input), "Expected transform() to propagate NullPointerException when the event is null");
    }

    @Test
    void testTransform_EventTriggersIllegalArgumentException() {
        // given
        IllegalArgThrowingConverter illegalConverter = new IllegalArgThrowingConverter();
        String invalidEvent = "INVALID_EVENT";
        String input = "sample text";
        // when / then
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> illegalConverter.transform(invalidEvent, input), "Expected transform() to propagate IllegalArgumentException for an invalid event");
        assertEquals("Invalid event supplied", thrown.getMessage());
    }

    @Test
    void testTransform_NullInputString_NoException() {
        // given
        // colour code does not depend on the event
        Object dummyEvent = new Object();
        String nullInput = null;
        // when
        String result = converter.transform(dummyEvent, nullInput);
        // then
        // StringBuilder.append(String) treats a null argument as the literal "null".
        String expected = new StringBuilder().append(ESC_START).append("31").append(ESC_END).append(// literal "null" inserted by StringBuilder
        "null").append(ESC_START).append(RESET).append(DEFAULT_FG).append(ESC_END).toString();
        assertEquals(expected, result, "Result should contain the literal \"null\" when input string is null");
    }
}