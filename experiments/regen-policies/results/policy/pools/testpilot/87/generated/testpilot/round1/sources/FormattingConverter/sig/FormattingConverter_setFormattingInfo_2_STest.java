package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormattingConverter_setFormattingInfo_2_STest {

    // A minimal concrete subclass of the abstract FormattingConverter
    private static class DummyConverter extends FormattingConverter<Object> {
        @Override
        protected String convert(Object event) {
            // simple constant payload to make formatting effects obvious
            return "x";
        }
    }

    @Test
    public void testSetFormattingInfo() {
        DummyConverter converter = new DummyConverter();

        // 1️⃣ Verify that a right‑aligned (default) formattingInfo pads on the left
        FormatInfo rightAligned = new FormatInfo(5, Integer.MAX_VALUE, false); // min=5, no max, right‑align
        converter.setFormattingInfo(rightAligned);
        StringBuilder sbRight = new StringBuilder();
        converter.format(null, sbRight);
        // Expected: 4 spaces + "x"
        assertEquals("    x", sbRight.toString());

        // 2️⃣ Verify that a left‑aligned formattingInfo pads on the right
        FormatInfo leftAligned = new FormatInfo(5, Integer.MAX_VALUE, true); // min=5, left‑align
        converter.setFormattingInfo(leftAligned);
        StringBuilder sbLeft = new StringBuilder();
        converter.format(null, sbLeft);
        // Expected: "x" + 4 spaces
        assertEquals("x    ", sbLeft.toString());

        // 3️⃣ Verify that maxLength truncates the output when it is longer than allowed
        FormatInfo truncating = new FormatInfo(0, 2, false); // max=2, no min
        converter.setFormattingInfo(truncating);
        StringBuilder sbTrunc = new StringBuilder();
        // Override convert to return a longer string for this part of the test
        FormattingConverter<Object> longConverter = new FormattingConverter<Object>() {
            @Override
            protected String convert(Object event) {
                return "abcdef";
            }
        };
        longConverter.setFormattingInfo(truncating);
        longConverter.format(null, sbTrunc);
        // Expected: first two characters only
        assertEquals("ab", sbTrunc.toString());
    }
}
