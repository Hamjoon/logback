package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.parser.FormattingInfo;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link FormattingConverter#write(StringBuilder, Object)}.
 */
public class FormattingConverter_write_3_STest {

    // Simple concrete implementation that just returns the event cast to String.
    private static class TestConverter extends FormattingConverter<Object> {
        @Override
        public String convert(Object event) {
            return (String) event;
        }
    }

    @Test
    public void testWrite() {
        // 1. Truncation when the string is longer than the max width.
        TestConverter truncatingConverter = new TestConverter();
        // max = 4, min = 0 (no padding), leftAlign = false (irrelevant for truncation)
        truncatingConverter.setFormattingInfo(new FormattingInfo(0, 4, false));

        StringBuilder sb1 = new StringBuilder();
        truncatingConverter.write(sb1, "abcdef"); // original length 6, max 4 -> keep last 4 chars
        assertThat(sb1.toString(), Matchers.equalTo("cdef"));

        // 2. Padding when the string is shorter than the min width, right‑aligned (default).
        TestConverter rightPadConverter = new TestConverter();
        // min = 6, max = Integer.MAX_VALUE (no truncation), leftAlign = false
        rightPadConverter.setFormattingInfo(new FormattingInfo(6, Integer.MAX_VALUE, false));

        StringBuilder sb2 = new StringBuilder();
        rightPadConverter.write(sb2, "ab"); // length 2, needs 4 leading spaces
        assertThat(sb2.toString(), Matchers.equalTo("    ab"));

        // 3. Padding when the string is shorter than the min width, left‑aligned.
        TestConverter leftPadConverter = new TestConverter();
        // min = 6, max = Integer.MAX_VALUE, leftAlign = true
        leftPadConverter.setFormattingInfo(new FormattingInfo(6, Integer.MAX_VALUE, true));

        StringBuilder sb3 = new StringBuilder();
        leftPadConverter.write(sb3, "xy"); // length 2, needs 4 trailing spaces
        assertThat(sb3.toString(), Matchers.equalTo("xy    "));

        // 4. Combination of truncation and left‑aligned padding.
        TestConverter comboConverter = new TestConverter();
        // min = 8, max = 5, leftAlign = true
        comboConverter.setFormattingInfo(new FormattingInfo(8, 5, true));

        StringBuilder sb4 = new StringBuilder();
        comboConverter.write(sb4, "1234567890"); // original 10 chars -> truncate to last 5: "67890"
        // then pad to min 8 on the right: "67890   "
        assertThat(sb4.toString(), Matchers.equalTo("67890   "));
    }
}
