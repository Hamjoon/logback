package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FormattingConverter_write_Test {

    private TestConverter converter;

    private StringBuilder buf;

    /**
     * A minimal concrete implementation of the abstract class so we can test the
     *  write method. The convert method simply returns the supplied event string.
     */
    private static class TestConverter extends FormattingConverter<String> {

        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Subclass used for the exception test where {@code convert} throws.
     */
    private static class ExceptionThrowingConverter extends FormattingConverter<String> {

        @Override
        public String convert(String event) {
            throw new IllegalStateException("convert failed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        converter = new TestConverter();
        buf = new StringBuilder();
    }

    /**
     * Helper that creates a mocked {@link FormatInfo} with the supplied
     *  properties.
     */
    private FormatInfo mockFormatInfo(int min, int max, boolean leftPad, boolean leftTruncate) {
        FormatInfo fi = mock(FormatInfo.class);
        when(fi.getMin()).thenReturn(min);
        when(fi.getMax()).thenReturn(max);
        when(fi.isLeftPad()).thenReturn(leftPad);
        when(fi.isLeftTruncate()).thenReturn(leftTruncate);
        return fi;
    }

    /**
     * Helper that configures the static {@link SpacePadder} methods so that they
     *  behave like simple space padding.
     */
    private MockedStatic<SpacePadder> mockSpacePadder() {
        MockedStatic<SpacePadder> mocked = mockStatic(SpacePadder.class);
        // spacePad(buf, min)  -> append exactly 'min' spaces
        mocked.when(() -> SpacePadder.spacePad(any(StringBuilder.class), anyInt())).thenAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            int count = invocation.getArgument(1);
            sb.append(" ".repeat(count));
            return null;
        });
        // leftPad(buf, s, min) -> prepend spaces so total length = min
        mocked.when(() -> SpacePadder.leftPad(any(StringBuilder.class), anyString(), anyInt())).thenAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            String s = invocation.getArgument(1);
            int min = invocation.getArgument(2);
            int pad = min - s.length();
            sb.append(" ".repeat(pad)).append(s);
            return null;
        });
        // rightPad(buf, s, min) -> append spaces so total length = min
        mocked.when(() -> SpacePadder.rightPad(any(StringBuilder.class), anyString(), anyInt())).thenAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            String s = invocation.getArgument(1);
            int min = invocation.getArgument(2);
            int pad = min - s.length();
            sb.append(s).append(" ".repeat(pad));
            return null;
        });
        return mocked;
    }

    @Test
    void write_withoutFormattingInfo_appendsConvertedString() {
        // given
        converter.setFormattingInfo(null);
        String event = "hello";
        // when
        converter.write(buf, event);
        // then
        assertEquals("hello", buf.toString());
    }

    @Test
    void write_nullStringAndMinGreaterZero_padsSpaces() {
        // given
        FormatInfo fi = mockFormatInfo(5, 0, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> mocked = mockSpacePadder()) {
            // when
            // convert(event) returns null
            converter.write(buf, null);
            // then
            // 5 spaces
            assertEquals("     ", buf.toString());
            mocked.verify(() -> SpacePadder.spacePad(buf, 5));
        }
    }

    @Test
    void write_stringLongerThanMax_leftTruncateTrue_keepsRightmost() {
        // given
        // max = 3, leftTruncate = true
        FormatInfo fi = mockFormatInfo(0, 3, false, true);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> ignored = mockSpacePadder()) {
            // when
            converter.write(buf, "abcdef");
            // then
            assertEquals("def", buf.toString());
        }
    }

    @Test
    void write_stringLongerThanMax_leftTruncateFalse_keepsLeftmost() {
        // given
        // max = 4, leftTruncate = false
        FormatInfo fi = mockFormatInfo(0, 4, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> ignored = mockSpacePadder()) {
            // when
            converter.write(buf, "1234567");
            // then
            assertEquals("1234", buf.toString());
        }
    }

    @Test
    void write_stringShorterThanMin_leftPadTrue_padsOnLeft() {
        // given
        // min = 6, leftPad = true
        FormatInfo fi = mockFormatInfo(6, 0, true, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> mocked = mockSpacePadder()) {
            // when
            converter.write(buf, "ab");
            // then
            // 4 spaces + "ab"
            assertEquals("    ab", buf.toString());
            mocked.verify(() -> SpacePadder.leftPad(buf, "ab", 6));
        }
    }

    @Test
    void write_stringShorterThanMin_leftPadFalse_padsOnRight() {
        // given
        // min = 5, leftPad = false
        FormatInfo fi = mockFormatInfo(5, 0, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> mocked = mockSpacePadder()) {
            // when
            converter.write(buf, "xyz");
            // then
            // "xyz" + 2 spaces
            assertEquals("xyz  ", buf.toString());
            mocked.verify(() -> SpacePadder.rightPad(buf, "xyz", 5));
        }
    }

    @Test
    void write_stringLengthWithinMinAndMax_appendsUnchanged() {
        // given
        // min=2, max=10
        FormatInfo fi = mockFormatInfo(2, 10, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> ignored = mockSpacePadder()) {
            // when
            converter.write(buf, "hello");
            // then
            assertEquals("hello", buf.toString());
        }
    }

    @Test
    void write_nullStringAndFormattingInfoWithMinZero_nothingAppended() {
        // formattingInfo.min == 0, convert returns null -> no padding, no output
        FormatInfo fi = mockFormatInfo(0, 10, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> ignored = mockSpacePadder()) {
            converter.write(buf, null);
            assertEquals("", buf.toString());
        }
    }

    @Test
    void write_nullStringAndFormattingInfoNull_appendsLiteralNull() {
        // formattingInfo is null, convert returns null -> StringBuilder.append(null) yields "null"
        converter.setFormattingInfo(null);
        converter.write(buf, null);
        assertEquals("null", buf.toString());
    }

    @Test
    void write_nullStringAndFormattingInfoMinFour_padsFourSpaces() {
        // formattingInfo.min = 4, leftPad false, leftTruncate false (max irrelevant)
        FormatInfo fi = mockFormatInfo(4, 10, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> mocked = mockSpacePadder()) {
            converter.write(buf, null);
            assertEquals("    ", buf.toString());
            mocked.verify(() -> SpacePadder.spacePad(buf, 4));
        }
    }

    @Test
    void write_stringLongerThanMax_leftTruncateTrue_keepsRightmostFour() {
        // max = 4, leftTruncate = true, event length 10
        FormatInfo fi = mockFormatInfo(0, 4, false, true);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> ignored = mockSpacePadder()) {
            converter.write(buf, "ABCDEFGHIJ");
            assertEquals("GHIJ", buf.toString());
        }
    }

    @Test
    void write_stringLongerThanMax_leftTruncateFalse_keepsLeftmostFour() {
        // max = 4, leftTruncate = false
        FormatInfo fi = mockFormatInfo(0, 4, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> ignored = mockSpacePadder()) {
            converter.write(buf, "ABCDEFGHIJ");
            assertEquals("ABCD", buf.toString());
        }
    }

    @Test
    void write_stringShorterThanMin_leftPadTrue_twoSpacesOnLeft() {
        // min = 5, leftPad = true, event length 3
        FormatInfo fi = mockFormatInfo(5, 10, true, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> mocked = mockSpacePadder()) {
            converter.write(buf, "abc");
            assertEquals("  abc", buf.toString());
            mocked.verify(() -> SpacePadder.leftPad(buf, "abc", 5));
        }
    }

    @Test
    void write_stringShorterThanMin_leftPadFalse_twoSpacesOnRight() {
        // min = 5, leftPad = false, event length 3
        FormatInfo fi = mockFormatInfo(5, 10, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> mocked = mockSpacePadder()) {
            converter.write(buf, "abc");
            assertEquals("abc  ", buf.toString());
            mocked.verify(() -> SpacePadder.rightPad(buf, "abc", 5));
        }
    }

    @Test
    void write_stringLengthBetweenMinAndMax_appendsUnchanged() {
        // min = 3, max = 10, event length 6
        FormatInfo fi = mockFormatInfo(3, 10, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> ignored = mockSpacePadder()) {
            converter.write(buf, "abcdef");
            assertEquals("abcdef", buf.toString());
        }
    }

    @Test
    void write_stringLengthEqualsMax_leftTruncateTrue_appendsUnchanged() {
        // min = 4, max = 4, leftTruncate = true
        FormatInfo fi = mockFormatInfo(4, 4, false, true);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> ignored = mockSpacePadder()) {
            converter.write(buf, "ABCD");
            assertEquals("ABCD", buf.toString());
        }
    }

    @Test
    void write_stringLengthEqualsMin_leftPadTrue_appendsUnchanged() {
        // min = 5, max = 10, leftPad = true, length == min
        FormatInfo fi = mockFormatInfo(5, 10, true, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> ignored = mockSpacePadder()) {
            converter.write(buf, "ABCDE");
            assertEquals("ABCDE", buf.toString());
        }
    }

    @Test
    void write_minGreaterThanMax_leftTruncateFalse_keepsLeftmostMaxChars() {
        // min = 5, max = 3, leftTruncate = false
        FormatInfo fi = mockFormatInfo(5, 3, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> ignored = mockSpacePadder()) {
            converter.write(buf, "ABCDEFGHI");
            assertEquals("ABC", buf.toString());
        }
    }

    @Test
    void write_minGreaterThanMax_leftPadTrue_padsToMin() {
        // min = 5, max = 3, leftPad = true
        FormatInfo fi = mockFormatInfo(5, 3, true, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> mocked = mockSpacePadder()) {
            converter.write(buf, "AB");
            assertEquals("   AB", buf.toString());
            mocked.verify(() -> SpacePadder.leftPad(buf, "AB", 5));
        }
    }

    @Test
    void write_maxZero_truncatesToEmptyString() {
        // min = 3, max = 0, leftTruncate = false
        FormatInfo fi = mockFormatInfo(3, 0, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> ignored = mockSpacePadder()) {
            converter.write(buf, "XYZ");
            assertEquals("", buf.toString());
        }
    }

    @Test
    void write_emptyStringWithMinTwo_rightPadsTwoSpaces() {
        // min = 2, max = 5, leftPad = false
        FormatInfo fi = mockFormatInfo(2, 5, false, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> mocked = mockSpacePadder()) {
            converter.write(buf, "");
            assertEquals("  ", buf.toString());
            mocked.verify(() -> SpacePadder.rightPad(buf, "", 2));
        }
    }

    @Test
    void write_formattingInfoNull_stringWithLeadingSpaces_appendedUnchanged() {
        converter.setFormattingInfo(null);
        converter.write(buf, "  hi");
        assertEquals("  hi", buf.toString());
    }

    @Test
    void write_nullBuffer_throwsNullPointerException() {
        // formattingInfo is irrelevant – the method will try to call buf.append(...)
        converter.setFormattingInfo(null);
        assertThrows(NullPointerException.class, () -> converter.write(null, "any"));
    }

    @Test
    void write_negativeMax_leftTruncateTrue_throwsStringIndexOutOfBoundsException() {
        // Using a real FormatInfo instance to avoid mocking the static padder
        FormatInfo fi = new FormatInfo(0, -1, false, true);
        converter.setFormattingInfo(fi);
        // No need to mock SpacePadder because truncation happens before any padding
        assertThrows(StringIndexOutOfBoundsException.class, () -> converter.write(buf, "abc"));
    }

    @Test
    void write_negativeMax_leftTruncateFalse_throwsStringIndexOutOfBoundsException() {
        FormatInfo fi = new FormatInfo(0, -2, false, false);
        converter.setFormattingInfo(fi);
        assertThrows(StringIndexOutOfBoundsException.class, () -> converter.write(buf, "abc"));
    }

    @Test
    void write_negativeMin_leftPadTrue_throwsIllegalArgumentExceptionFromSpacePadder() {
        // min is negative – the code will attempt to call SpacePadder.leftPad with a
        // negative target width. We mock SpacePadder to throw the expected exception.
        FormatInfo fi = mockFormatInfo(-5, 10, true, false);
        converter.setFormattingInfo(fi);
        try (MockedStatic<SpacePadder> mocked = mockStatic(SpacePadder.class)) {
            mocked.when(() -> SpacePadder.leftPad(any(StringBuilder.class), anyString(), eq(-5))).thenThrow(new IllegalArgumentException("negative width"));
            assertThrows(IllegalArgumentException.class, () -> converter.write(buf, "abc"));
        }
    }

    @Test
    void write_convertThrowsIllegalStateException_propagatesException() {
        ExceptionThrowingConverter excConverter = new ExceptionThrowingConverter();
        excConverter.setFormattingInfo(null);
        assertThrows(IllegalStateException.class, () -> excConverter.write(buf, "trigger"));
    }
}
