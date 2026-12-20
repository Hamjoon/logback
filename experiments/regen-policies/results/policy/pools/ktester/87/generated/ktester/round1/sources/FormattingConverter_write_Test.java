package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FormattingConverter_write_Test {

    private TestConverter converter;

    @Mock
    private FormatInfo mockFormatInfo;

    /**
     * Simple concrete implementation of the abstract class for testing purposes.
     */
    private static class TestConverter extends FormattingConverter<String> {

        @Override
        public String convert(String event) {
            // In this test converter the event itself is the string to be formatted.
            return event;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        converter = new TestConverter();
    }

    @Test
    void write_withoutFormattingInfo_appendsConvertedString() {
        // given
        StringBuilder buf = new StringBuilder();
        String event = "event1";
        // when
        converter.write(buf, event);
        // then
        assertEquals("event1", buf.toString(), "When formattingInfo is null the method should simply append the result of convert(event)");
    }

    @Test
    void write_nullStringAndMinGreaterThanZero_callsSpacePad() {
        // given
        StringBuilder buf = new StringBuilder();
        // convert will return null
        String event = null;
        when(mockFormatInfo.getMin()).thenReturn(4);
        when(mockFormatInfo.getMax()).thenReturn(10);
        converter.setFormattingInfo(mockFormatInfo);
        try (MockedStatic<SpacePadder> spacePadderMock = mockStatic(SpacePadder.class)) {
            // when
            converter.write(buf, event);
            // then
            spacePadderMock.verify(() -> SpacePadder.spacePad(buf, 4));
            assertEquals("", buf.toString(), "Buffer should remain unchanged because the static method is mocked");
        }
    }

    @Test
    void write_stringLongerThanMax_leftTruncateTrue_keepsRightmostCharacters() {
        // given
        StringBuilder buf = new StringBuilder();
        // length 10
        String event = "ABCDEFGHIJ";
        when(mockFormatInfo.getMin()).thenReturn(0);
        when(mockFormatInfo.getMax()).thenReturn(4);
        when(mockFormatInfo.isLeftTruncate()).thenReturn(true);
        converter.setFormattingInfo(mockFormatInfo);
        // when
        converter.write(buf, event);
        // then
        assertEquals("GHIJ", buf.toString(), "When leftTruncate is true the right‑most 'max' characters should be kept");
    }

    @Test
    void write_stringLongerThanMax_leftTruncateFalse_keepsLeftmostCharacters() {
        // given
        StringBuilder buf = new StringBuilder();
        // length 10
        String event = "ABCDEFGHIJ";
        when(mockFormatInfo.getMin()).thenReturn(0);
        when(mockFormatInfo.getMax()).thenReturn(4);
        when(mockFormatInfo.isLeftTruncate()).thenReturn(false);
        converter.setFormattingInfo(mockFormatInfo);
        // when
        converter.write(buf, event);
        // then
        assertEquals("ABCD", buf.toString(), "When leftTruncate is false the left‑most 'max' characters should be kept");
    }

    @Test
    void write_stringShorterThanMin_leftPadTrue_callsLeftPad() {
        // given
        StringBuilder buf = new StringBuilder();
        // length 2
        String event = "ab";
        when(mockFormatInfo.getMin()).thenReturn(5);
        when(mockFormatInfo.getMax()).thenReturn(10);
        when(mockFormatInfo.isLeftPad()).thenReturn(true);
        converter.setFormattingInfo(mockFormatInfo);
        try (MockedStatic<SpacePadder> spacePadderMock = mockStatic(SpacePadder.class)) {
            // when
            converter.write(buf, event);
            // then
            spacePadderMock.verify(() -> SpacePadder.leftPad(buf, "ab", 5));
            assertEquals("", buf.toString(), "Buffer content is delegated to SpacePadder.leftPad, so we verify the call only");
        }
    }

    @Test
    void write_stringShorterThanMin_leftPadFalse_callsRightPad() {
        // given
        StringBuilder buf = new StringBuilder();
        // length 2
        String event = "ab";
        when(mockFormatInfo.getMin()).thenReturn(5);
        when(mockFormatInfo.getMax()).thenReturn(10);
        when(mockFormatInfo.isLeftPad()).thenReturn(false);
        converter.setFormattingInfo(mockFormatInfo);
        try (MockedStatic<SpacePadder> spacePadderMock = mockStatic(SpacePadder.class)) {
            // when
            converter.write(buf, event);
            // then
            spacePadderMock.verify(() -> SpacePadder.rightPad(buf, "ab", 5));
            assertEquals("", buf.toString(), "Buffer content is delegated to SpacePadder.rightPad, so we verify the call only");
        }
    }

    @Test
    void write_stringLengthWithinBounds_appendsStringDirectly() {
        // given
        StringBuilder buf = new StringBuilder();
        // length 5
        String event = "abcde";
        when(mockFormatInfo.getMin()).thenReturn(3);
        when(mockFormatInfo.getMax()).thenReturn(8);
        converter.setFormattingInfo(mockFormatInfo);
        // when
        converter.write(buf, event);
        // then
        assertEquals("abcde", buf.toString(), "When length is between min and max the original string should be appended");
    }

    @Test
    void write_nullStringAndZeroMin_doesNotPad() {
        // given
        StringBuilder buf = new StringBuilder();
        // convert returns null
        String event = null;
        when(mockFormatInfo.getMin()).thenReturn(0);
        when(mockFormatInfo.getMax()).thenReturn(10);
        converter.setFormattingInfo(mockFormatInfo);
        try (MockedStatic<SpacePadder> spacePadderMock = mockStatic(SpacePadder.class)) {
            // when
            converter.write(buf, event);
            // then
            spacePadderMock.verifyNoInteractions();
            assertEquals("", buf.toString(), "With min == 0 no padding should be performed and the buffer stays empty");
        }
    }

    @Test
    void write_stringLengthExactlyEqualsMax_appendsStringDirectly() {
        // given
        StringBuilder buf = new StringBuilder();
        // length 5
        String event = "12345";
        when(mockFormatInfo.getMin()).thenReturn(2);
        when(mockFormatInfo.getMax()).thenReturn(5);
        converter.setFormattingInfo(mockFormatInfo);
        // when
        converter.write(buf, event);
        // then
        assertEquals("12345", buf.toString(), "When length equals max no truncation should happen");
    }

    @Test
    void write_stringLengthExactlyEqualsMin_appendsStringDirectly() {
        // given
        StringBuilder buf = new StringBuilder();
        // length 2
        String event = "12";
        when(mockFormatInfo.getMin()).thenReturn(2);
        when(mockFormatInfo.getMax()).thenReturn(5);
        converter.setFormattingInfo(mockFormatInfo);
        // when
        converter.write(buf, event);
        // then
        assertEquals("12", buf.toString(), "When length equals min no padding should happen");
    }

    @Test
    void write_leftPadWhenStringShorterThanMin_producesExpectedSpaces() {
        // This test demonstrates the *effect* of left padding without mocking
        // SpacePadder – we use a simple real implementation for illustration.
        // In the real Logback code SpacePadder.leftPad pads with spaces.
        // We'll provide our own stubbed version via a MockedStatic that
        // performs the expected behaviour.
        // given
        StringBuilder buf = new StringBuilder();
        // length 3, needs 2 spaces on the left to reach min=5
        String event = "abc";
        when(mockFormatInfo.getMin()).thenReturn(5);
        when(mockFormatInfo.getMax()).thenReturn(10);
        when(mockFormatInfo.isLeftPad()).thenReturn(true);
        converter.setFormattingInfo(mockFormatInfo);
        try (MockedStatic<SpacePadder> spacePadderMock = mockStatic(SpacePadder.class)) {
            // make the mocked leftPad actually add spaces so we can assert the result
            spacePadderMock.when(() -> SpacePadder.leftPad(any(StringBuilder.class), anyString(), anyInt())).thenAnswer(invocation -> {
                StringBuilder b = invocation.getArgument(0);
                String s = invocation.getArgument(1);
                int min = invocation.getArgument(2);
                int pad = min - s.length();
                for (int i = 0; i < pad; i++) {
                    b.append(' ');
                }
                b.append(s);
                return null;
            });
            // when
            converter.write(buf, event);
            // then
            assertEquals("  abc", buf.toString(), "Left padding should result in two leading spaces");
        }
    }

    @Test
    void write_rightPadWhenStringShorterThanMin_producesExpectedSpaces() {
        // given
        StringBuilder buf = new StringBuilder();
        // length 3, needs 2 spaces on the right to reach min=5
        String event = "abc";
        when(mockFormatInfo.getMin()).thenReturn(5);
        when(mockFormatInfo.getMax()).thenReturn(10);
        when(mockFormatInfo.isLeftPad()).thenReturn(false);
        converter.setFormattingInfo(mockFormatInfo);
        try (MockedStatic<SpacePadder> spacePadderMock = mockStatic(SpacePadder.class)) {
            // make the mocked rightPad actually add spaces
            spacePadderMock.when(() -> SpacePadder.rightPad(any(StringBuilder.class), anyString(), anyInt())).thenAnswer(invocation -> {
                StringBuilder b = invocation.getArgument(0);
                String s = invocation.getArgument(1);
                int min = invocation.getArgument(2);
                b.append(s);
                int pad = min - s.length();
                for (int i = 0; i < pad; i++) {
                    b.append(' ');
                }
                return null;
            });
            // when
            converter.write(buf, event);
            // then
            assertEquals("abc  ", buf.toString(), "Right padding should result in two trailing spaces");
        }
    }
}
