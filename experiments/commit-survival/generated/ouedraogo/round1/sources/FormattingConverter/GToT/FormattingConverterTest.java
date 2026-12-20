package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormattingConverterTest {

    /**
     * Simple concrete converter used for the tests.
     * It returns a predefined string (or {@code null}) regardless of the event.
     */
    private static class DummyConverter extends FormattingConverter<String> {
        private final String toReturn;

        DummyConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(String event) {
            return toReturn;
        }
    }

    /** Helper that creates a fresh StringBuilder, calls write, and returns the built string. */
    private String applyWrite(FormattingConverter<String> conv, StringBuilder buf, String event) {
        conv.write(buf, event);
        return buf.toString();
    }

    /* --------------------------------------------------------------
     *  Basic getter / setter tests
     * -------------------------------------------------------------- */

    @Test
    public void getAndSetFormattingInfo_returnsSameInstance() {
        DummyConverter conv = new DummyConverter("x");
        FormatInfo info = new FormatInfo(2, 5);
        conv.setFormattingInfo(info);
        assertSame(info, conv.getFormattingInfo());
    }

    @Test(expected = IllegalStateException.class)
    public void setFormattingInfo_twice_throwsIllegalStateException() {
        DummyConverter conv = new DummyConverter("x");
        conv.setFormattingInfo(new FormatInfo(1, 3));
        // second call must fail
        conv.setFormattingInfo(new FormatInfo(2, 4));
    }

    /* --------------------------------------------------------------
     *  write() – formattingInfo == null
     * -------------------------------------------------------------- */

    @Test
    public void write_withoutFormattingInfo_appendsConvertedString() {
        DummyConverter conv = new DummyConverter("hello");
        StringBuilder sb = new StringBuilder();
        applyWrite(conv, sb, "anyEvent");
        assertEquals("hello", sb.toString());
    }

    /* --------------------------------------------------------------
     *  write() – convert(event) returns null
     * -------------------------------------------------------------- */

    @Test
    public void write_nullStringWithMinPadsWithSpaces() {
        DummyConverter conv = new DummyConverter(null);
        conv.setFormattingInfo(new FormatInfo(4, Integer.MAX_VALUE)); // min = 4
        StringBuilder sb = new StringBuilder();
        applyWrite(conv, sb, "event");
        assertEquals("    ", sb.toString());               // four spaces
        assertEquals(4, sb.length());
    }

    @Test
    public void write_nullStringWithMinZeroWritesNothing() {
        DummyConverter conv = new DummyConverter(null);
        conv.setFormattingInfo(new FormatInfo(0, Integer.MAX_VALUE));
        StringBuilder sb = new StringBuilder();
        applyWrite(conv, sb, "event");
        assertEquals("", sb.toString());
        assertEquals(0, sb.length());
    }

    /* --------------------------------------------------------------
     *  write() – string longer than max (truncation)
     * -------------------------------------------------------------- */

    @Test
    public void write_stringLongerThanMax_leftTruncateKeepsRightmost() {
        DummyConverter conv = new DummyConverter("abcdef");
        // leftTruncate = true, min = 0, max = 3
        conv.setFormattingInfo(new FormatInfo(0, 3, false, true));
        StringBuilder sb = new StringBuilder();
        applyWrite(conv, sb, "event");
        assertEquals("def", sb.toString());
    }

    @Test
    public void write_stringLongerThanMax_rightTruncateKeepsLeftmost() {
        DummyConverter conv = new DummyConverter("abcdef");
        // leftTruncate = false (default), min = 0, max = 3
        conv.setFormattingInfo(new FormatInfo(0, 3, false, false));
        StringBuilder sb = new StringBuilder();
        applyWrite(conv, sb, "event");
        assertEquals("abc", sb.toString());
    }

    /* --------------------------------------------------------------
     *  write() – string shorter than min (padding)
     * -------------------------------------------------------------- */

    @Test
    public void write_stringShorterThanMin_leftPadAddsSpacesOnLeft() {
        DummyConverter conv = new DummyConverter("xy");
        // leftPad = true, min = 5, max = Integer.MAX_VALUE
        conv.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE, true, false));
        StringBuilder sb = new StringBuilder();
        applyWrite(conv, sb, "event");
        assertEquals("   xy", sb.toString()); // three leading spaces
        assertEquals(5, sb.length());
    }

    @Test
    public void write_stringShorterThanMin_rightPadAddsSpacesOnRight() {
        DummyConverter conv = new DummyConverter("xy");
        // leftPad = false, min = 5
        conv.setFormattingInfo(new FormatInfo(5, Integer.MAX_VALUE, false, false));
        StringBuilder sb = new StringBuilder();
        applyWrite(conv, sb, "event");
        assertEquals("xy   ", sb.toString()); // three trailing spaces
        assertEquals(5, sb.length());
    }

    /* --------------------------------------------------------------
     *  write() – string length between min and max (no change)
     * -------------------------------------------------------------- */

    @Test
    public void write_stringLengthWithinBounds_isUnchanged() {
        DummyConverter conv = new DummyConverter("12345");
        // min = 3, max = 10
        conv.setFormattingInfo(new FormatInfo(3, 10));
        StringBuilder sb = new StringBuilder();
        applyWrite(conv, sb, "event");
        assertEquals("12345", sb.toString());
        assertEquals(5, sb.length());
    }

    /* --------------------------------------------------------------
     *  Additional sanity checks
     * -------------------------------------------------------------- */

    @Test
    public void write_stringExactlyMin_isNotPadded() {
        DummyConverter conv = new DummyConverter("abcd");
        conv.setFormattingInfo(new FormatInfo(4, 10, true, false));
        StringBuilder sb = new StringBuilder();
        applyWrite(conv, sb, "event");
        assertEquals("abcd", sb.toString());
    }

    @Test
    public void write_stringExactlyMax_isNotTruncated() {
        DummyConverter conv = new DummyConverter("abcd");
        conv.setFormattingInfo(new FormatInfo(0, 4, false, true));
        StringBuilder sb = new StringBuilder();
        applyWrite(conv, sb, "event");
        assertEquals("abcd", sb.toString());
    }
}
