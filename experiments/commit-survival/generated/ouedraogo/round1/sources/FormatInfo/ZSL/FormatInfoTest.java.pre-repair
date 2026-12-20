package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    // ---------- Constructor Tests ----------
    @Test
    public void defaultConstructor_initializesFieldsToDefaults() {
        FormatInfo fi = new FormatInfo();
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void twoArgConstructor_setsMinAndMaxLeavesBooleansTrue() {
        FormatInfo fi = new FormatInfo(10, 20);
        assertEquals(10, fi.getMin());
        assertEquals(20, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void fullConstructor_setsAllFieldsCorrectly() {
        FormatInfo fi = new FormatInfo(1, 2, false, false);
        assertEquals(1, fi.getMin());
        assertEquals(2, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    // ---------- Setter / Getter Tests ----------
    @Test
    public void settersChangeCorrespondingFields() {
        FormatInfo fi = new FormatInfo();
        fi.setMin(5);
        fi.setMax(15);
        fi.setLeftPad(false);
        fi.setLeftTruncate(false);

        assertEquals(5, fi.getMin());
        assertEquals(15, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    // ---------- valueOf Parsing Tests ----------
    @Test
    public void valueOf_parsesPositiveMinOnly() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_parsesNegativeMinOnly_setsLeftPadFalse() {
        FormatInfo fi = FormatInfo.valueOf("-5");
        assertEquals(5, fi.getMin());
        assertTrue(fi.isLeftPad() == false);
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_parsesMaxOnly() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_parsesNegativeMaxOnly_setsLeftTruncateFalse() {
        FormatInfo fi = FormatInfo.valueOf(".-7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_parsesBothPositive() {
        FormatInfo fi = FormatInfo.valueOf("5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_parsesBothNegative_setsBothBooleansFalse() {
        FormatInfo fi = FormatInfo.valueOf("-5.-7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_emptyString_returnsDefaults() {
        FormatInfo fi = FormatInfo.valueOf("");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test(expected = NullPointerException.class)
    public void valueOf_nullString_throwsNullPointerException() {
        FormatInfo.valueOf(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_endsWithDot_throwsIllegalArgumentException() {
        FormatInfo.valueOf("5.");
    }

    // ---------- equals & hashCode Tests ----------
    @Test
    public void equals_sameObject_returnsTrue() {
        FormatInfo fi = new FormatInfo(1, 2, true, true);
        assertTrue(fi.equals(fi));
    }

    @Test
    public void equals_identicalValues_returnsTrue() {
        FormatInfo a = new FormatInfo(1, 2, true, false);
        FormatInfo b = new FormatInfo(1, 2, true, false);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equals_differentMin_returnsFalse() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(3, 2, true, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentMax_returnsFalse() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(1, 5, true, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentLeftPad_returnsFalse() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(1, 2, false, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentLeftTruncate_returnsFalse() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(1, 2, true, false);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_nullOrOtherClass_returnsFalse() {
        FormatInfo fi = new FormatInfo();
        assertFalse(fi.equals(null));
        assertFalse(fi.equals("some string"));
    }

    // ---------- toString Tests ----------
    @Test
    public void toString_containsAllFieldsInCorrectOrder() {
        FormatInfo fi = new FormatInfo(3, 9, false, true);
        String s = fi.toString();
        assertThat(s, startsWith("FormatInfo("));
        assertThat(s, containsString("3"));
        assertThat(s, containsString("9"));
        assertThat(s, containsString("false"));
        assertThat(s, containsString("true"));
        assertThat(s, endsWith(")"));
    }
}
