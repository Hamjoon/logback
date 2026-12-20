package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FormattingConverter_write_Test {

    private StringBuilder buf;

    private TestConverter converter;

    private FormatInfo formatInfoMock;

    private MockedStatic<SpacePadder> spacePadderMockedStatic;

    /**
     * Concrete subclass used for most tests – it simply returns a preset value.
     */
    private static class TestConverter extends FormattingConverter<String> {

        private final String toReturn;

        private final boolean throwOnNullEvent;

        TestConverter(String toReturn) {
            this(toReturn, false);
        }

        TestConverter(String toReturn, boolean throwOnNullEvent) {
            this.toReturn = toReturn;
            this.throwOnNullEvent = throwOnNullEvent;
        }

        @Override
        public String convert(String event) {
            if (throwOnNullEvent && event == null) {
                throw new NullPointerException("event is null");
            }
            return toReturn;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        buf = new StringBuilder();
        // default converter returns "default"
        converter = new TestConverter("default");
        formatInfoMock = mock(FormatInfo.class);
        // Mock static methods of SpacePadder – can be closed inside a test
        // when we need the real implementation.
        spacePadderMockedStatic = Mockito.mockStatic(SpacePadder.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock
        spacePadderMockedStatic.close();
    }

    @Test
    void whenFormattingInfoIsNull_thenAppendConvertedString() {
        // given
        // explicit, though default is null
        converter.setFormattingInfo(null);
        // when
        converter.write(buf, "anyEvent");
        // then
        assertEquals("default", buf.toString());
    }

    @Test
    void whenConvertedStringIsNull_andMinGreaterThanZero_thenSpacePadIsCalled() {
        // given
        converter = new TestConverter(null);
        when(formatInfoMock.getMin()).thenReturn(5);
        when(formatInfoMock.getMax()).thenReturn(10);
        converter.setFormattingInfo(formatInfoMock);
        // when
        converter.write(buf, "event");
        // then
        spacePadderMockedStatic.verify(() -> SpacePadder.spacePad(buf, 5));
        // static mock does not modify buffer
        assertEquals(0, buf.length());
    }

    @Test
    void whenStringLongerThanMax_andLeftTruncateTrue_thenAppendRightmostSubstring() {
        // given
        // length 10
        converter = new TestConverter("ABCDEFGHIJ");
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(4);
        when(formatInfoMock.isLeftTruncate()).thenReturn(true);
        converter.setFormattingInfo(formatInfoMock);
        // when
        converter.write(buf, "event");
        // then
        // last 4 chars
        assertEquals("GHIJ", buf.toString());
    }

    @Test
    void whenStringLongerThanMax_andLeftTruncateFalse_thenAppendLeftmostSubstring() {
        // given
        // length 10
        converter = new TestConverter("ABCDEFGHIJ");
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(4);
        when(formatInfoMock.isLeftTruncate()).thenReturn(false);
        converter.setFormattingInfo(formatInfoMock);
        // when
        converter.write(buf, "event");
        // then
        // first 4 chars
        assertEquals("ABCD", buf.toString());
    }

    @Test
    void whenStringShorterThanMin_andLeftPadTrue_thenLeftPadIsUsed() {
        // given
        // length 2
        converter = new TestConverter("ab");
        when(formatInfoMock.getMin()).thenReturn(5);
        when(formatInfoMock.getMax()).thenReturn(10);
        when(formatInfoMock.isLeftPad()).thenReturn(true);
        converter.setFormattingInfo(formatInfoMock);
        // when
        converter.write(buf, "event");
        // then
        spacePadderMockedStatic.verify(() -> SpacePadder.leftPad(buf, "ab", 5));
        // static method does the actual padding
        assertEquals(0, buf.length());
    }

    @Test
    void whenStringShorterThanMin_andLeftPadFalse_thenRightPadIsUsed() {
        // given
        // length 2
        converter = new TestConverter("ab");
        when(formatInfoMock.getMin()).thenReturn(5);
        when(formatInfoMock.getMax()).thenReturn(10);
        when(formatInfoMock.isLeftPad()).thenReturn(false);
        converter.setFormattingInfo(formatInfoMock);
        // when
        converter.write(buf, "event");
        // then
        spacePadderMockedStatic.verify(() -> SpacePadder.rightPad(buf, "ab", 5));
        assertEquals(0, buf.length());
    }

    @Test
    void whenStringLengthWithinMinAndMax_thenAppendStringDirectly() {
        // given
        // length 5
        converter = new TestConverter("abcde");
        when(formatInfoMock.getMin()).thenReturn(3);
        when(formatInfoMock.getMax()).thenReturn(10);
        converter.setFormattingInfo(formatInfoMock);
        // when
        converter.write(buf, "event");
        // then
        assertEquals("abcde", buf.toString());
    }

    @Test
    void whenFormattingInfoIsNull_andConvertReturnsNull_thenAppendLiteralNull() {
        // given
        converter = new TestConverter(null);
        converter.setFormattingInfo(null);
        // when
        converter.write(buf, "anyEvent");
        // then
        // StringBuilder.append(null) yields "null"
        assertEquals("null", buf.toString());
    }

    @Test
    void whenConvertedStringIsNull_andMinZero_thenNoPadding() {
        // given
        converter = new TestConverter(null);
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(10);
        converter.setFormattingInfo(formatInfoMock);
        // when
        converter.write(buf, "event");
        // then
        spacePadderMockedStatic.verifyNoInteractions();
        assertEquals(0, buf.length());
    }

    // ---------- Group: Length equals max ----------
    @ParameterizedTest(name = "[{index}] leftTruncate={0}")
    @CsvSource({ "false", "true" })
    void whenLengthEqualsMax_thenNoTruncation(boolean leftTruncate) {
        // given
        // length 4
        converter = new TestConverter("abcd");
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(4);
        when(formatInfoMock.isLeftTruncate()).thenReturn(leftTruncate);
        converter.setFormattingInfo(formatInfoMock);
        // when
        converter.write(buf, "event");
        // then
        assertEquals("abcd", buf.toString());
    }

    // ---------- Group: Max less than min (truncation precedence) ----------
    @ParameterizedTest(name = "[{index}] leftTruncate={0}")
    @CsvSource({ "false, abc", "true, bcd" })
    void whenMaxLessThanMin_thenTruncateBeforePadding(boolean leftTruncate, String expected) {
        // given
        // length 4
        converter = new TestConverter("abcd");
        // min > max
        when(formatInfoMock.getMin()).thenReturn(5);
        when(formatInfoMock.getMax()).thenReturn(3);
        when(formatInfoMock.isLeftTruncate()).thenReturn(leftTruncate);
        converter.setFormattingInfo(formatInfoMock);
        // when
        converter.write(buf, "event");
        // then
        assertEquals(expected, buf.toString());
    }

    // ---------- Group: Zero max truncation ----------
    @ParameterizedTest(name = "[{index}] leftTruncate={0}")
    @CsvSource({ "false", "true" })
    void whenMaxZero_thenResultIsEmpty(boolean leftTruncate) {
        // given
        converter = new TestConverter("xyz");
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(0);
        when(formatInfoMock.isLeftTruncate()).thenReturn(leftTruncate);
        converter.setFormattingInfo(formatInfoMock);
        // when
        converter.write(buf, "event");
        // then
        assertEquals("", buf.toString());
    }

    // ---------- Group: Empty string handling ----------
    @ParameterizedTest(name = "[{index}] leftPad={0}")
    @CsvSource({ "true, 5", "false, 5" })
    void whenEmptyString_andPadding_thenPadAccordingToFlag(boolean leftPad, int min) {
        // we close the static mock so the real SpacePadder implementation runs
        spacePadderMockedStatic.close();
        // given
        // empty string
        converter = new TestConverter("");
        when(formatInfoMock.getMin()).thenReturn(min);
        when(formatInfoMock.getMax()).thenReturn(10);
        when(formatInfoMock.isLeftPad()).thenReturn(leftPad);
        converter.setFormattingInfo(formatInfoMock);
        // when
        converter.write(buf, "event");
        // then
        // empty string adds no characters
        String expected = " ".repeat(min);
        assertEquals(expected, buf.toString());
    }

    // ---------- Group: Null buffer argument ----------
    @Test
    void whenBufferIsNull_thenThrowNullPointerException() {
        // given
        converter.setFormattingInfo(null);
        // when / then
        assertThrows(NullPointerException.class, () -> converter.write(null, "any"));
    }

    // ---------- Group: convert(event) throws NullPointerException for null event ----------
    @Test
    void whenConvertThrowsNPE_onNullEvent_thenPropagateException() {
        // given a converter that throws NPE on null event
        converter = new TestConverter("ignored", true);
        converter.setFormattingInfo(null);
        // when / then
        assertThrows(NullPointerException.class, () -> converter.write(buf, null));
    }

    // ---------- Group: Negative max value – right truncate ----------
    @Test
    void whenNegativeMax_andLeftTruncateFalse_thenIndexOutOfBounds() {
        // given
        converter = new TestConverter("abc");
        when(formatInfoMock.getMin()).thenReturn(0);
        // negative max
        when(formatInfoMock.getMax()).thenReturn(-1);
        when(formatInfoMock.isLeftTruncate()).thenReturn(false);
        converter.setFormattingInfo(formatInfoMock);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> converter.write(buf, "event"));
    }

    // ---------- Group: Negative max value – left truncate ----------
    @Test
    void whenNegativeMax_andLeftTruncateTrue_thenIndexOutOfBounds() {
        // given
        converter = new TestConverter("abc");
        when(formatInfoMock.getMin()).thenReturn(0);
        // negative max
        when(formatInfoMock.getMax()).thenReturn(-2);
        when(formatInfoMock.isLeftTruncate()).thenReturn(true);
        converter.setFormattingInfo(formatInfoMock);
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> converter.write(buf, "event"));
    }

    // ---------- Group: Negative min value used for padding ----------
    @Test
    void whenNegativeMin_andStringIsNull_thenSpacePadThrowsIllegalArgumentException() {
        // keep the static mock to verify the exception is thrown from SpacePadder
        // given
        converter = new TestConverter(null);
        when(formatInfoMock.getMin()).thenReturn(-5);
        when(formatInfoMock.getMax()).thenReturn(10);
        converter.setFormattingInfo(formatInfoMock);
        // configure the static mock to throw when called with negative count
        spacePadderMockedStatic.when(() -> SpacePadder.spacePad(any(), eq(-5))).thenThrow(new IllegalArgumentException("negative pad count"));
        // when / then
        assertThrows(IllegalArgumentException.class, () -> converter.write(buf, "ANY"));
        // verify the static method was indeed invoked
        spacePadderMockedStatic.verify(() -> SpacePadder.spacePad(buf, -5));
    }
}
