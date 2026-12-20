package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.parser.FormattingInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_write_3_SBTest {

    @Test
    public void testWrite() {
        // A simple concrete FormattingConverter that returns the event string,
        // but returns null for the sentinel "NULL".
        FormattingConverter<String> conv = new FormattingConverter<String>() {
            @Override
            public String convert(String event) {
                return "NULL".equals(event) ? null : event;
            }
        };

        // -----------------------------------------------------------------
        // 1. No FormattingInfo – the string should be appended unchanged.
        // -----------------------------------------------------------------
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abc");
        assertEquals("abc", sb.toString());

        // -----------------------------------------------------------------
        // 2. Left‑pad (pad on the left) when the string is shorter than min.
        // -----------------------------------------------------------------
        FormattingInfo leftPadInfo = new FormattingInfo();
        leftPadInfo.setMin(5);               // require at least 5 characters
        leftPadInfo.setMax(Integer.MAX_VALUE);
        leftPadInfo.setLeftPad(true);        // pad on the left
        conv.setFormattingInfo(leftPadInfo);

        sb.setLength(0);
        conv.write(sb, "a");
        assertEquals("    a", sb.toString()); // 4 spaces + 'a'

        // -----------------------------------------------------------------
        // 3. Right‑pad (pad on the right) when the string is shorter than min.
        // -----------------------------------------------------------------
        FormattingInfo rightPadInfo = new FormattingInfo();
        rightPadInfo.setMin(6);
        rightPadInfo.setMax(Integer.MAX_VALUE);
        rightPadInfo.setLeftPad(false);      // pad on the right
        conv.setFormattingInfo(rightPadInfo);

        sb.setLength(0);
        conv.write(sb, "ab");
        assertEquals("ab    ", sb.toString()); // 'ab' + 4 spaces

        // -----------------------------------------------------------------
        // 4. Left‑truncate (keep the rightmost characters) when the string
        //    exceeds max.
        // -----------------------------------------------------------------
        FormattingInfo leftTruncateInfo = new FormattingInfo();
        leftTruncateInfo.setMin(0);
        leftTruncateInfo.setMax(3);          // keep at most 3 chars
        leftTruncateInfo.setLeftTruncate(true);
        conv.setFormattingInfo(leftTruncateInfo);

        sb.setLength(0);
        conv.write(sb, "abcdef");
        assertEquals("def", sb.toString()); // rightmost 3 chars

        // -----------------------------------------------------------------
        // 5. Right‑truncate (keep the leftmost characters) when the string
        //    exceeds max.
        // -----------------------------------------------------------------
        FormattingInfo rightTruncateInfo = new FormattingInfo();
        rightTruncateInfo.setMin(0);
        rightTruncateInfo.setMax(4);
        rightTruncateInfo.setLeftTruncate(false);
        conv.setFormattingInfo(rightTruncateInfo);

        sb.setLength(0);
        conv.write(sb, "1234567");
        assertEquals("1234", sb.toString()); // leftmost 4 chars

        // -----------------------------------------------------------------
        // 6. Event conversion returns null – should be padded with spaces
        //    up to the minimum width.
        // -----------------------------------------------------------------
        FormattingInfo nullPadInfo = new FormattingInfo();
        nullPadInfo.setMin(4);
        nullPadInfo.setMax(Integer.MAX_VALUE);
        nullPadInfo.setLeftPad(false); // direction does not matter for null
        conv.setFormattingInfo(nullPadInfo);

        sb.setLength(0);
        conv.write(sb, "NULL"); // convert returns null
        assertEquals("    ", sb.toString()); // four spaces
    }
}
