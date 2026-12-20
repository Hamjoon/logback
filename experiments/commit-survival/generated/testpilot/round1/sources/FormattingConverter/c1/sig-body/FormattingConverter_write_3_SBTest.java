package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.parser.FormattingInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingConverter_write_3_SBTest {

    /**
     * A simple concrete FormattingConverter that returns a pre‑configured string
     * from {@link #convert(Object)}.
     */
    private static class TestConverter extends FormattingConverter<String> {
        private final String result;

        TestConverter(String result) {
            this.result = result;
        }

        @Override
        public String convert(String event) {
            return result;
        }
    }

    @Test
    public void testWrite() {
        // 1. No FormattingInfo – should just append the converted string.
        {
            TestConverter c = new TestConverter("hello");
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("hello", sb.toString());
        }

        // 2. Converted value is null and a minimum width is set – should pad with spaces.
        {
            TestConverter c = new TestConverter(null);
            FormattingInfo fi = new FormattingInfo(4, Integer.MAX_VALUE); // min=4, max=MAX
            c.setFormattingInfo(fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("    ", sb.toString()); // four spaces
        }

        // 3. String longer than max, leftTruncate = false – keep leftmost characters.
        {
            TestConverter c = new TestConverter("abcdef");
            FormattingInfo fi = new FormattingInfo(0, 3); // min=0, max=3
            fi.setLeftTruncate(false);
            c.setFormattingInfo(fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("abc", sb.toString());
        }

        // 4. String longer than max, leftTruncate = true – keep rightmost characters.
        {
            TestConverter c = new TestConverter("abcdef");
            FormattingInfo fi = new FormattingInfo(0, 3);
            fi.setLeftTruncate(true);
            c.setFormattingInfo(fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("def", sb.toString());
        }

        // 5. String shorter than min, leftPad = true – pad on the left.
        {
            TestConverter c = new TestConverter("ab");
            FormattingInfo fi = new FormattingInfo(5, Integer.MAX_VALUE); // min=5
            fi.setLeftPad(true);
            c.setFormattingInfo(fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("   ab", sb.toString()); // three spaces before "ab"
        }

        // 6. String shorter than min, leftPad = false – pad on the right.
        {
            TestConverter c = new TestConverter("ab");
            FormattingInfo fi = new FormattingInfo(5, Integer.MAX_VALUE);
            fi.setLeftPad(false);
            c.setFormattingInfo(fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("ab   ", sb.toString()); // three spaces after "ab"
        }

        // 7. String length within min‑max bounds – should be appended unchanged.
        {
            TestConverter c = new TestConverter("abcd");
            FormattingInfo fi = new FormattingInfo(2, 5); // min=2, max=5
            c.setFormattingInfo(fi);
            StringBuilder sb = new StringBuilder();
            c.write(sb, "ignored");
            assertEquals("abcd", sb.toString());
        }
    }
}
