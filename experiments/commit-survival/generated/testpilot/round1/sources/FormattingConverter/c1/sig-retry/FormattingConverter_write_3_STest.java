package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.parser.FormattingInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_write_3_STest {

    /**
     * Tests the {@link FormattingConverter#write(StringBuilder, Object)} method with
     * various {@link FormattingInfo} configurations:
     * <ul>
     *   <li>default formatting (no padding/truncation)</li>
     *   <li>minimum width padding (right‑aligned)</li>
     *   <li>minimum width padding (left‑aligned)</li>
     *   <li>maximum width truncation</li>
     *   <li>combined minimum/maximum width with left‑alignment</li>
     * </ul>
     */
    @Test
    public void testWrite() {
        // Concrete FormattingConverter that simply returns the event string.
        FormattingConverter<String> converter = new FormattingConverter<String>() {
            @Override
            public String convert(String event) {
                return event;
            }
        };

        // 1. Default formatting – should output the string unchanged.
        StringBuilder sb = new StringBuilder();
        converter.write(sb, "abc");
        assertEquals("abc", sb.toString());

        // 2. Minimum width padding, right‑aligned (default leftAlign = false).
        sb.setLength(0);
        converter.setFormattingInfo(new FormattingInfo(5, Integer.MAX_VALUE, false));
        converter.write(sb, "abc");
        assertEquals("  abc", sb.toString()); // two leading spaces

        // 3. Minimum width padding, left‑aligned.
        sb.setLength(0);
        converter.setFormattingInfo(new FormattingInfo(5, Integer.MAX_VALUE, true));
        converter.write(sb, "abc");
        assertEquals("abc  ", sb.toString()); // two trailing spaces

        // 4. Maximum width truncation (keep rightmost characters).
        sb.setLength(0);
        converter.setFormattingInfo(new FormattingInfo(0, 2, false));
        converter.write(sb, "abcde");
        assertEquals("de", sb.toString());

        // 5. Combined min/max with left‑alignment.
        //   Input "abcdef", max=3 → "def", then min=5 left‑aligned → "def  ".
        sb.setLength(0);
        converter.setFormattingInfo(new FormattingInfo(5, 3, true));
        converter.write(sb, "abcdef");
        assertEquals("def  ", sb.toString());
    }
}
