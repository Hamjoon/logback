package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingInfo;
import ch.qos.logback.core.pattern.FormattingConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_write_3_STest {

    // Simple concrete implementation of FormattingConverter for testing
    private static class TestConverter extends FormattingConverter<Object> {
        @Override
        protected String convert(Object event) {
            // The event itself is expected to be a String in our tests
            return (String) event;
        }
    }

    @Test
    public void testWrite() {
        // ---------- Right‑aligned padding (default) ----------
        TestConverter conv = new TestConverter();
        // min width = 5, no max limit, right‑aligned (leftAlign = false)
        conv.setFormattingInfo(new FormattingInfo(5, Integer.MAX_VALUE, false));
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ab");
        assertEquals("   ab", sb.toString());

        // ---------- Left‑aligned padding ----------
        sb.setLength(0); // clear buffer
        // min width = 5, left‑aligned (leftAlign = true)
        conv.setFormattingInfo(new FormattingInfo(5, Integer.MAX_VALUE, true));
        conv.write(sb, "ab");
        assertEquals("ab   ", sb.toString());

        // ---------- Truncation with max width ----------
        sb.setLength(0); // clear buffer
        // no minimum width, max width = 3, right‑aligned (irrelevant for truncation)
        conv.setFormattingInfo(new FormattingInfo(0, 3, false));
        conv.write(sb, "abcdef");
        assertEquals("abc", sb.toString());
    }
}
