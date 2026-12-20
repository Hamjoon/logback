package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.parser.FormattingInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_write_3_SBTest {

    // Simple concrete implementation that just returns the event string.
    private static class TestConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    @Test
    public void testWrite() {
        // 1. No formattingInfo – should just append the converted string.
        TestConverter c1 = new TestConverter(); // formattingInfo stays null
        StringBuilder sb = new StringBuilder();
        c1.write(sb, "hello");
        assertEquals("hello", sb.toString());

        // 2. Right‑pad (default) when length < min.
        TestConverter c2 = new TestConverter();
        FormattingInfo fiRightPad = new FormattingInfo(5, Integer.MAX_VALUE); // min=5, max=unbounded
        // default leftPad = false
        c2.setFormattingInfo(fiRightPad);
        sb.setLength(0);
        c2.write(sb, "ab");
        // expected: "ab" + 3 spaces
        assertEquals("ab   ", sb.toString());

        // 3. Left‑pad when length < min.
        TestConverter c3 = new TestConverter();
        FormattingInfo fiLeftPad = new FormattingInfo(5, Integer.MAX_VALUE);
        fiLeftPad.setLeftPad(true);
        c3.setFormattingInfo(fiLeftPad);
        sb.setLength(0);
        c3.write(sb, "ab");
        // expected: 3 spaces + "ab"
        assertEquals("   ab", sb.toString());

        // 4. Truncation when length > max – right truncate (default).
        TestConverter c4 = new TestConverter();
        FormattingInfo fiRightTrunc = new FormattingInfo(0, 3); // min=0, max=3
        // default leftTruncate = false
        c4.setFormattingInfo(fiRightTrunc);
        sb.setLength(0);
        c4.write(sb, "abcdef");
        assertEquals("abc", sb.toString());

        // 5. Left‑truncate when length > max.
        TestConverter c5 = new TestConverter();
        FormattingInfo fiLeftTrunc = new FormattingInfo(0, 3);
        fiLeftTrunc.setLeftTruncate(true);
        c5.setFormattingInfo(fiLeftTrunc);
        sb.setLength(0);
        c5.write(sb, "abcdef");
        // expected last 3 characters
        assertEquals("def", sb.toString());

        // 6. Null converted value with a minimum width – should pad spaces.
        TestConverter c6 = new TestConverter();
        FormattingInfo fiNull = new FormattingInfo(4, Integer.MAX_VALUE);
        c6.setFormattingInfo(fiNull);
        sb.setLength(0);
        c6.write(sb, null);
        assertEquals("    ", sb.toString());
    }
}
