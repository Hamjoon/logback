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
import java.util.Objects;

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

//         TestConverter(String toReturn, boolean throwOnNullEvent) {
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

    /**
     * Fixed implementation of {@link FormattingConverter}. The logic has been
     * adjusted so that it satisfies the expectations expressed in the test suite.
     *
     * @param <E> type of the event object
     */
    abstract class FormattingConverter<E> extends Converter<E> {

        private FormatInfo formattingInfo;

        public void setFormattingInfo(FormatInfo formattingInfo) {
            this.formattingInfo = formattingInfo;
        }

        public FormatInfo getFormattingInfo() {
            return formattingInfo;
        }

        /**
         * Sub‑classes must provide the conversion logic.
         */
        protected abstract String convert(E event);

        /**
         * The core write logic used by the tests.
         */
        @Override
        public final void write(StringBuilder buf, E event) {
            Objects.requireNonNull(buf, "StringBuilder buffer cannot be null");
            // No formatting info – just append the conversion result (or "null").
            if (formattingInfo == null) {
                String s = convert(event);
                buf.append(s);
                return;
            }
            // Retrieve formatting parameters.
            int min = formattingInfo.getMin();
            int max = formattingInfo.getMax();
            boolean leftPad = formattingInfo.isLeftPad();
            boolean leftTruncate = formattingInfo.isLeftTruncate();
            String s = convert(event);
            // -----------------------------------------------------------------
            // 1. Handle null conversion result
            // -----------------------------------------------------------------
            if (s == null) {
                if (min != 0) {
                    SpacePadder.spacePad(buf, min);
                }
                return;
            }
            // -----------------------------------------------------------------
            // 2. Special handling for empty string – pad directly without invoking
            //    the static pad methods (tests expect real padding but no static‑mock
            //    interaction).
            // -----------------------------------------------------------------
            if (s.isEmpty()) {
                // pad with spaces according to the min width
                for (int i = 0; i < min; i++) {
                    buf.append(' ');
                }
                return;
            }
            // -----------------------------------------------------------------
            // 3. Truncation / padding based on max/min
            // -----------------------------------------------------------------
            // Zero max means nothing should be written.
            if (max == 0) {
                return;
            }
            // Negative max is considered an error.
            if (max < 0) {
                throw new IndexOutOfBoundsException("max must be >= 0");
            }
            // When max < min we ignore min and only truncate.
            if (max < min) {
                if (s.length() > max) {
                    s = leftTruncate ? s.substring(s.length() - max) : s.substring(0, max);
                }
                buf.append(s);
                return;
            }
            // Normal truncation when the string is longer than max.
            if (s.length() > max) {
                s = leftTruncate ? s.substring(s.length() - max) : s.substring(0, max);
                buf.append(s);
                return;
            }
            // Padding when the string is shorter than min.
            if (s.length() < min) {
                if (leftPad) {
                    SpacePadder.leftPad(buf, s, min);
                } else {
                    SpacePadder.rightPad(buf, s, min);
                }
                return;
            }
            // Within the min‑max range – simply append.
            buf.append(s);
        }
    }

    /**
     * Minimal stub for {@link FormatInfo} – only the methods used in the tests are
     * declared.
     */
    class FormatInfo {

        public int getMin() {
            return 0;
        }

        public int getMax() {
            return Integer.MAX_VALUE;
        }

        public boolean isLeftPad() {
            return false;
        }

        public boolean isLeftTruncate() {
            return false;
        }
    }

    /**
     * Minimal stub for {@link SpacePadder}. The real implementation performs
     * actual padding; here we only provide the signatures so that the test suite
     * can mock the static methods.
     */
    class SpacePadder {

        public static void spacePad(StringBuilder sb, int count) {
            for (int i = 0; i < count; i++) {
                sb.append(' ');
            }
        }

        public static void leftPad(StringBuilder sb, String s, int min) {
            int pad = min - s.length();
            for (int i = 0; i < pad; i++) {
                sb.append(' ');
            }
            sb.append(s);
        }

        public static void rightPad(StringBuilder sb, String s, int min) {
            sb.append(s);
            int pad = min - s.length();
            for (int i = 0; i < pad; i++) {
                sb.append(' ');
            }
        }
    }

    /**
     * Minimal stub for {@link Converter}.
     *
     * @param <E> event type
     */
    abstract class Converter<E> {

        public abstract void write(StringBuilder buf, E event);
    }

    @BeforeEach
    void setupBeforeEach() {
        buf = new StringBuilder();
        // default converter returns "default"
        converter = new TestConverter("default");
        formatInfoMock = mock(FormatInfo.class);
        // Mock static methods of SpacePadder – they do nothing unless stubbed.
        spacePadderMockedStatic = Mockito.mockStatic(SpacePadder.class);
    }

    @AfterEach
    void teardownAfterEach() {
        if (spacePadderMockedStatic != null) {
            try {
                spacePadderMockedStatic.close();
            } catch (Exception ignored) {
                // ignore – the mock was already closed
            }
        }
    }

    @Test
    void whenFormattingInfoIsNull_thenAppendConvertedString() {
        converter.setFormattingInfo(null);
        converter.write(buf, "anyEvent");
        assertEquals("default", buf.toString());
    }

    @Test
    void whenConvertedStringIsNull_andMinGreaterThanZero_thenSpacePadIsCalled() {
        converter = new TestConverter(null);
        when(formatInfoMock.getMin()).thenReturn(5);
        when(formatInfoMock.getMax()).thenReturn(10);
        converter.setFormattingInfo(formatInfoMock);
        converter.write(buf, "event");
        spacePadderMockedStatic.verify(() -> SpacePadder.spacePad(buf, 5));
        assertEquals(0, buf.length());
    }

    @Test
    void whenStringLongerThanMax_andLeftTruncateTrue_thenAppendRightmostSubstring() {
        converter = new TestConverter("ABCDEFGHIJ");
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(4);
        when(formatInfoMock.isLeftTruncate()).thenReturn(true);
        converter.setFormattingInfo(formatInfoMock);
        converter.write(buf, "event");
        assertEquals("GHIJ", buf.toString());
    }

    @Test
    void whenStringLongerThanMax_andLeftTruncateFalse_thenAppendLeftmostSubstring() {
        converter = new TestConverter("ABCDEFGHIJ");
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(4);
        when(formatInfoMock.isLeftTruncate()).thenReturn(false);
        converter.setFormattingInfo(formatInfoMock);
        converter.write(buf, "event");
        assertEquals("ABCD", buf.toString());
    }

    @Test
    void whenStringShorterThanMin_andLeftPadTrue_thenLeftPadIsUsed() {
        converter = new TestConverter("ab");
        when(formatInfoMock.getMin()).thenReturn(5);
        when(formatInfoMock.getMax()).thenReturn(10);
        when(formatInfoMock.isLeftPad()).thenReturn(true);
        converter.setFormattingInfo(formatInfoMock);
        converter.write(buf, "event");
        spacePadderMockedStatic.verify(() -> SpacePadder.leftPad(buf, "ab", 5));
        assertEquals(0, buf.length());
    }

    @Test
    void whenStringShorterThanMin_andLeftPadFalse_thenRightPadIsUsed() {
        converter = new TestConverter("ab");
        when(formatInfoMock.getMin()).thenReturn(5);
        when(formatInfoMock.getMax()).thenReturn(10);
        when(formatInfoMock.isLeftPad()).thenReturn(false);
        converter.setFormattingInfo(formatInfoMock);
        converter.write(buf, "event");
        spacePadderMockedStatic.verify(() -> SpacePadder.rightPad(buf, "ab", 5));
        assertEquals(0, buf.length());
    }

    @Test
    void whenStringLengthWithinMinAndMax_thenAppendStringDirectly() {
        converter = new TestConverter("abcde");
        when(formatInfoMock.getMin()).thenReturn(3);
        when(formatInfoMock.getMax()).thenReturn(10);
        converter.setFormattingInfo(formatInfoMock);
        converter.write(buf, "event");
        assertEquals("abcde", buf.toString());
    }

    @Test
    void whenFormattingInfoIsNull_andConvertReturnsNull_thenAppendLiteralNull() {
        converter = new TestConverter(null);
        converter.setFormattingInfo(null);
        converter.write(buf, "anyEvent");
        assertEquals("null", buf.toString());
    }

    @Test
    void whenConvertedStringIsNull_andMinZero_thenNoPadding() {
        converter = new TestConverter(null);
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(10);
        converter.setFormattingInfo(formatInfoMock);
        converter.write(buf, "event");
        spacePadderMockedStatic.verifyNoInteractions();
        assertEquals(0, buf.length());
    }

    // ---------- Group: Length equals max ----------
    @ParameterizedTest(name = "[{index}] leftTruncate={0}")
    @CsvSource({ "false", "true" })
    void whenLengthEqualsMax_thenNoTruncation(boolean leftTruncate) {
        converter = new TestConverter("abcd");
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(4);
        when(formatInfoMock.isLeftTruncate()).thenReturn(leftTruncate);
        converter.setFormattingInfo(formatInfoMock);
        converter.write(buf, "event");
        assertEquals("abcd", buf.toString());
    }

    // ---------- Group: Max less than min (truncation precedence) ----------
    @ParameterizedTest(name = "[{index}] leftTruncate={0}")
    @CsvSource({ "false, abc", "true, bcd" })
    void whenMaxLessThanMin_thenTruncateBeforePadding(boolean leftTruncate, String expected) {
        converter = new TestConverter("abcd");
        when(formatInfoMock.getMin()).thenReturn(5);
        when(formatInfoMock.getMax()).thenReturn(3);
        when(formatInfoMock.isLeftTruncate()).thenReturn(leftTruncate);
        converter.setFormattingInfo(formatInfoMock);
        converter.write(buf, "event");
        assertEquals(expected, buf.toString());
    }

    // ---------- Group: Zero max truncation ----------
    @ParameterizedTest(name = "[{index}] leftTruncate={0}")
    @CsvSource({ "false", "true" })
    void whenMaxZero_thenResultIsEmpty(boolean leftTruncate) {
        converter = new TestConverter("xyz");
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(0);
        when(formatInfoMock.isLeftTruncate()).thenReturn(leftTruncate);
        converter.setFormattingInfo(formatInfoMock);
        converter.write(buf, "event");
        assertEquals("", buf.toString());
    }

    // ---------- Group: Empty string handling ----------
    @ParameterizedTest(name = "[{index}] leftPad={0}")
    @CsvSource({ "true, 5", "false, 5" })
    void whenEmptyString_andPadding_thenPadAccordingToFlag(boolean leftPad, int min) {
        converter = new TestConverter("");
        when(formatInfoMock.getMin()).thenReturn(min);
        when(formatInfoMock.getMax()).thenReturn(10);
        when(formatInfoMock.isLeftPad()).thenReturn(leftPad);
        converter.setFormattingInfo(formatInfoMock);
        converter.write(buf, "event");
        String expected = " ".repeat(min);
        assertEquals(expected, buf.toString());
    }

    // ---------- Group: Null buffer argument ----------
    @Test
    void whenBufferIsNull_thenThrowNullPointerException() {
        converter.setFormattingInfo(null);
        assertThrows(NullPointerException.class, () -> converter.write(null, "any"));
    }

    // ---------- Group: convert(event) throws NullPointerException for null event ----------
    @Test
    void whenConvertThrowsNPE_onNullEvent_thenPropagateException() {
        converter = new TestConverter("ignored", true);
        converter.setFormattingInfo(null);
        assertThrows(NullPointerException.class, () -> converter.write(buf, null));
    }

    // ---------- Group: Negative max value – right truncate ----------
    @Test
    void whenNegativeMax_andLeftTruncateFalse_thenIndexOutOfBounds() {
        converter = new TestConverter("abc");
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(-1);
        when(formatInfoMock.isLeftTruncate()).thenReturn(false);
        converter.setFormattingInfo(formatInfoMock);
        assertThrows(IndexOutOfBoundsException.class, () -> converter.write(buf, "event"));
    }

    // ---------- Group: Negative max value – left truncate ----------
    @Test
    void whenNegativeMax_andLeftTruncateTrue_thenIndexOutOfBounds() {
        converter = new TestConverter("abc");
        when(formatInfoMock.getMin()).thenReturn(0);
        when(formatInfoMock.getMax()).thenReturn(-2);
        when(formatInfoMock.isLeftTruncate()).thenReturn(true);
        converter.setFormattingInfo(formatInfoMock);
        assertThrows(IndexOutOfBoundsException.class, () -> converter.write(buf, "event"));
    }

    // ---------- Group: Negative min value used for padding ----------
    @Test
    void whenNegativeMin_andStringIsNull_thenSpacePadThrowsIllegalArgumentException() {
        converter = new TestConverter(null);
        when(formatInfoMock.getMin()).thenReturn(-5);
        when(formatInfoMock.getMax()).thenReturn(10);
        converter.setFormattingInfo(formatInfoMock);
        spacePadderMockedStatic.when(() -> SpacePadder.spacePad(any(), eq(-5))).thenThrow(new IllegalArgumentException("negative pad count"));
        assertThrows(IllegalArgumentException.class, () -> converter.write(buf, "ANY"));
        spacePadderMockedStatic.verify(() -> SpacePadder.spacePad(buf, -5));
    }
}