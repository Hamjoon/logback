package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    /* ---------- Constructor tests ---------- */

    @Test
    public void defaultConstructor_initializesDefaults() {
        FormatInfo fi = new FormatInfo();
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void twoArgConstructor_initializesGivenValues() {
        FormatInfo fi = new FormatInfo(5, 10);
        assertEquals(5, fi.getMin());
        assertEquals(10, fi.getMax());
        // flags keep default values
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void fourArgConstructor_initializesAllFields() {
        FormatInfo fi = new FormatInfo(3, 8, false, false);
        assertEquals(3, fi.getMin());
        assertEquals(8, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    /* ---------- valueOf(String) tests ---------- */

    @Test(expected = NullPointerException.class)
    public void valueOf_nullString_throwsNullPointerException() {
        FormatInfo.valueOf(null);
    }

    @Test
    public void valueOf_emptyString_returnsDefaultInstance() {
        FormatInfo fi = FormatInfo.valueOf("");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_onlyPositiveMin_setsMinAndKeepsDefaults() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMin_makesMinPositiveAndDisablesLeftPad() {
        FormatInfo fi = FormatInfo.valueOf("-5");
        assertEquals(5, fi.getMin());
        assertTrue(fi.isLeftPad() == false);
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_onlyPositiveMax_setsMaxAndKeepsDefaults() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMax_makesMaxPositiveAndDisablesLeftTruncate() {
        FormatInfo fi = FormatInfo.valueOf(".-7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftTruncate() == false);
        assertTrue(fi.isLeftPad());
    }

    @Test
    public void valueOf_positiveMinAndMax_setsBothCorrectly() {
        FormatInfo fi = FormatInfo.valueOf("5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMinPositiveMax_disablesLeftPadOnly() {
        FormatInfo fi = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi.getMin());
        assertFalse(fi.isLeftPad());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_positiveMinNegativeMax_disablesLeftTruncateOnly() {
        FormatInfo fi = FormatInfo.valueOf("5.-7");
        assertEquals(5, fi.getMin());
        assertTrue(fi.isLeftPad());
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMinAndMax_disablesBothFlags() {
        FormatInfo fi = FormatInfo.valueOf("-5.-7");
        assertEquals(5, fi.getMin());
        assertFalse(fi.isLeftPad());
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_endingWithDot_throwsIllegalArgumentException() {
        try {
            FormatInfo.valueOf("5.");
            fail("Expected IllegalArgumentException because string ends with '.'");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("should not end with '.'"));
        }
    }

    /* ---------- Getter / Setter tests ---------- */

    @Test
    public void setters_modifyStateAccordingly() {
        FormatInfo fi = new FormatInfo();
        fi.setMin(12);
        fi.setMax(34);
        fi.setLeftPad(false);
        fi.setLeftTruncate(false);

        assertEquals(12, fi.getMin());
        assertEquals(34, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    /* ---------- equals & hashCode tests ---------- */

    @Test
    public void equals_sameObject_returnsTrue() {
        FormatInfo fi = new FormatInfo(1, 2, true, true);
        assertTrue(fi.equals(fi));
    }

    @Test
    public void equals_equalObjects_returnTrueAndHashCodesMatch() {
        FormatInfo a = new FormatInfo(3, 9, false, true);
        FormatInfo b = new FormatInfo(3, 9, false, true);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equals_differentMin_returnsFalse() {
        FormatInfo a = new FormatInfo(1, 5, true, true);
        FormatInfo b = new FormatInfo(2, 5, true, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentMax_returnsFalse() {
        FormatInfo a = new FormatInfo(1, 5, true, true);
        FormatInfo b = new FormatInfo(1, 6, true, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentLeftPad_returnsFalse() {
        FormatInfo a = new FormatInfo(1, 5, true, true);
        FormatInfo b = new FormatInfo(1, 5, false, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentLeftTruncate_returnsFalse() {
        FormatInfo a = new FormatInfo(1, 5, true, true);
        FormatInfo b = new FormatInfo(1, 5, true, false);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_nullOrOtherClass_returnsFalse() {
        FormatInfo fi = new FormatInfo();
        assertFalse(fi.equals(null));
        assertFalse(fi.equals("not a FormatInfo"));
    }

    /* ---------- toString test ---------- */

    @Test
    public void toString_returnsExpectedFormat() {
        FormatInfo fi = new FormatInfo(4, 8, false, true);
        String expected = "FormatInfo(4, 8, false, true)";
        assertEquals(expected, fi.toString());
    }
}
