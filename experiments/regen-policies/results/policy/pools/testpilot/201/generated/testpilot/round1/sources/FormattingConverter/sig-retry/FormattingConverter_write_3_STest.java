package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.parser.FormattingInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_write_3_STest {

    // Simple concrete implementation of FormattingConverter for testing.
    private static class TestConverter extends FormattingConverter<Object> {
        @Override
        public String convert(Object event) {
            // The event itself is expected to be a String in our tests.
            return (String) event;
        }
    }

    @Test
    public void testWrite() {
        // ---------- Test right‑aligned padding (min width) ----------
        TestConverter converter = new TestConverter();
        FormattingInfo padInfo = new FormattingInfo();
        padInfo.setMin(5);                     // require at least 5 characters
        padInfo.setMax(Integer.MAX_VALUE);    // no truncation
        padInfo.setLeftAlign(false);          // right‑aligned (default)
        converter.setFormattingInfo(padInfo);

        StringBuilder sb = new StringBuilder();
        converter.write(sb, "abc");           // length 3, needs 2 spaces in front
        assertEquals("  abc", sb.toString());

        // ---------- Test truncation (max width) ----------
        FormattingInfo truncInfo = new FormattingInfo();
        truncInfo.setMin(0);
        truncInfo.setMax(2);                  // keep only last 2 characters
        truncInfo.setLeftAlign(false);
        converter.setFormattingInfo(truncInfo);

        sb.setLength(0);
        converter.write(sb, "abcdef");
        // According to Logback's FormattingConverter, truncation keeps the rightmost characters.
        assertEquals("ef", sb.toString());

        // ---------- Test left‑aligned padding ----------
        FormattingInfo leftPadInfo = new FormattingInfo();
        leftPadInfo.setMin(5);                // require at least 5 characters
        leftPadInfo.setMax(Integer.MAX_VALUE);
        leftPadInfo.setLeftAlign(true);       // left‑aligned
        converter.setFormattingInfo(leftPadInfo);

        sb.setLength(0);
        converter.write(sb, "abc");
        assertEquals("abc  ", sb.toString());
    }
}
