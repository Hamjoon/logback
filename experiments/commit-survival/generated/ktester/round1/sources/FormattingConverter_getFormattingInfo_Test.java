package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class FormattingConverter_getFormattingInfo_Test {

    private TestFormattingConverter converter;

    /**
     * Simple concrete subclass used only for testing the getter/setter logic.
     */
    private static class TestFormattingConverter extends FormattingConverter<Object> {

        @Override
        public String convert(Object event) {
            // Conversion logic is irrelevant for these tests.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        converter = new TestFormattingConverter();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        converter = null;
    }

    @Test
    @DisplayName("getFormattingInfo() returns the value set via setFormattingInfo()")
    void testGetFormattingInfoReturnsSetValue() {
        // given
        // Use the constructor that matches the available signatures (int, int, boolean, boolean)
        FormatInfo expected = new FormatInfo(5, 10, true, false);
        converter.setFormattingInfo(expected);
        // when
        FormatInfo actual = converter.getFormattingInfo();
        // then
        assertSame(expected, actual, "The getter should return the exact instance set by the setter");
    }

    @Test
    @DisplayName("getFormattingInfo() returns null when no formatting info has been set")
    void testGetFormattingInfoReturnsNullByDefault() {
        // given – a freshly created converter with no formatting info set
        // when
        FormatInfo actual = converter.getFormattingInfo();
        // then
        assertNull(actual, "The default formattingInfo should be null before any setter call");
    }
}
