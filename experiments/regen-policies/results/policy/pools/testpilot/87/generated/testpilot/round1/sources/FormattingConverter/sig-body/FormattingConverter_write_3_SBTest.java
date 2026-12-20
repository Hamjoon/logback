package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_write_3_SBTest {

    // Simple concrete implementation that just returns the event string.
    private static class TestConverter extends FormattingConverter<String> {
        @Override
        protected String convert(String event) {
            return event;
        }
    }

    @Test
    public void testWrite() {
        TestConverter conv = new TestConverter();
        StringBuilder sb = new StringBuilder();

        // 1. No FormattingInfo – should simply append the string.
        conv.write(sb, "abc");
        assertEquals("abc", sb.toString());

        // 2. Left‑pad (min > length, leftAlign = false).
        FormattingInfo leftPadInfo = new FormattingInfo();
        leftPadInfo.setMin(5);
        leftPadInfo.setMax(Integer.MAX_VALUE);
        leftPadInfo.setLeftAlign(false); // left pad
        conv.setFormattingInfo(leftPadInfo);
        sb.setLength(0);
        conv.write(sb, "x");
        assertEquals("    x", sb.toString());

        // 3. Right‑pad (min > length, leftAlign = true).
        FormattingInfo rightPadInfo = new FormattingInfo();
        rightPadInfo.setMin(4);
        rightPadInfo.setMax(Integer.MAX_VALUE);
        rightPadInfo.setLeftAlign(true); // right pad
        conv.setFormattingInfo(rightPadInfo);
        sb.setLength(0);
        conv.write(sb, "y");
        assertEquals("y   ", sb.toString());

        // 4. Right‑truncate (max < length, leftTruncate = false).
        FormattingInfo rightTruncInfo = new FormattingInfo();
        rightTruncInfo.setMin(0);
        rightTruncInfo.setMax(3);
        rightTruncInfo.setLeftTruncate(false);
        conv.setFormattingInfo(rightTruncInfo);
        sb.setLength(0);
        conv.write(sb, "12345");
        assertEquals("123", sb.toString());

        // 5. Left‑truncate (max < length, leftTruncate = true).
        FormattingInfo leftTruncInfo = new FormattingInfo();
        leftTruncInfo.setMin(0);
        leftTruncInfo.setMax(2);
        leftTruncInfo.setLeftTruncate(true);
        conv.setFormattingInfo(leftTruncInfo);
        sb.setLength(0);
        conv.write(sb, "abcdef");
        assertEquals("ef", sb.toString());

        // 6. Null event with min > 0 – should pad spaces.
        FormattingInfo nullPadInfo = new FormattingInfo();
        nullPadInfo.setMin(3);
        nullPadInfo.setMax(Integer.MAX_VALUE);
        conv.setFormattingInfo(nullPadInfo);
        sb.setLength(0);
        conv.write(sb, null);
        assertEquals("   ", sb.toString());

        // 7. Null event with min = 0 – should produce nothing.
        FormattingInfo nullNoPadInfo = new FormattingInfo();
        nullNoPadInfo.setMin(0);
        conv.setFormattingInfo(nullNoPadInfo);
        sb.setLength(0);
        conv.write(sb, null);
        assertEquals("", sb.toString());
    }
}
