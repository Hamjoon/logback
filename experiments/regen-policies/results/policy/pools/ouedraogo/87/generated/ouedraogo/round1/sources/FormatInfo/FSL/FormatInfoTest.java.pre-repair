package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    /* ------------------------------------------------------------
     *  valueOf() parsing tests
     * ------------------------------------------------------------ */

    @Test(expected = NullPointerException.class)
    public void valueOf_nullString_throwsNPE() {
        FormatInfo.valueOf(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_endsWithDot_throwsIAE() {
        FormatInfo.valueOf("5.");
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
    public void valueOf_positiveMinOnly() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMinOnly_setsLeftPadFalse() {
        FormatInfo fi = FormatInfo.valueOf("-5");
        assertEquals(5, fi.getMin());
        assertTrue(fi.isLeftPad() == false);
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_positiveMaxOnly() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMaxOnly_setsLeftTruncateFalse() {
        FormatInfo fi = FormatInfo.valueOf(".-7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_positiveMinAndMax() {
        FormatInfo fi = FormatInfo.valueOf("5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMinAndMax_setsBothFlagsFalse() {
        FormatInfo fi = FormatInfo.valueOf("-5.-7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test(expected = NumberFormatException.class)
    public void valueOf_invalidNumber_throwsNumberFormatException() {
        FormatInfo.valueOf("abc.def");
    }

    /* ------------------------------------------------------------
     *  Getter / Setter tests
     * ------------------------------------------------------------ */

    @Test
    public void gettersAndSetters_workCorrectly() {
        FormatInfo fi = new FormatInfo();

        fi.setMin(10);
        fi.setMax(20);
        fi.setLeftPad(false);
        fi.setLeftTruncate(false);

        assertEquals(10, fi.getMin());
        assertEquals(20, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    /* ------------------------------------------------------------
     *  equals() / hashCode() contract tests
     * ------------------------------------------------------------ */

    @Test
    public void equals_sameReference_returnsTrue() {
        FormatInfo fi = new FormatInfo(1, 2, true, true);
        assertTrue(fi.equals(fi));
    }

    @Test
    public void equals_equalObjects_returnTrue() {
        FormatInfo a = new FormatInfo(3, 4, false, true);
        FormatInfo b = new FormatInfo(3, 4, false, true);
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
    public void equals_nullOrDifferentClass_returnsFalse() {
        FormatInfo fi = new FormatInfo();
        assertFalse(fi.equals(null));
        assertFalse(fi.equals("some string"));
    }

    /* ------------------------------------------------------------
     *  toString() format test
     * ------------------------------------------------------------ */

    @Test
    public void toString_containsAllFields() {
        FormatInfo fi = new FormatInfo(12, 34, false, true);
        String txt = fi.toString();
        assertThat(txt, startsWith("FormatInfo("));
        assertThat(txt, containsString("12"));
        assertThat(txt, containsString("34"));
        assertThat(txt, containsString("false"));
        assertThat(txt, containsString("true"));
        assertThat(txt, endsWith(")"));
    }

    /* ------------------------------------------------------------
     *  Constructor overload tests
     * ------------------------------------------------------------ */

    @Test
    public void defaultConstructor_initializesDefaults() {
        FormatInfo fi = new FormatInfo();
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void twoArgConstructor_initializesMinAndMax() {
        FormatInfo fi = new FormatInfo(7, 9);
        assertEquals(7, fi.getMin());
        assertEquals(9, fi.getMax());
        // flags retain default values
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
}
