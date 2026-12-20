package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    /* ----------------------------------------------------------------------
     *  1. List of public methods (for reference)
     * ----------------------------------------------------------------------
     *
     *  public FormatInfo()
     *  public FormatInfo(int min, int max)
     *  public FormatInfo(int min, int max, boolean leftPad, boolean leftTruncate)
     *  public static FormatInfo valueOf(String str) throws IllegalArgumentException
     *  public boolean isLeftPad()
     *  public void setLeftPad(boolean leftAlign)
     *  public int getMax()
     *  public void setMax(int max)
     *  public int getMin()
     *  public void setMin(int min)
     *  public boolean isLeftTruncate()
     *  public void setLeftTruncate(boolean leftTruncate)
     *  public boolean equals(Object o)
     *  public int hashCode()
     *  public String toString()
     *
     */

    /* ----------------------------------------------------------------------
     *  2. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void defaultConstructor_initialValues() {
        FormatInfo fi = new FormatInfo();
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void twoArgConstructor_setsMinAndMax() {
        FormatInfo fi = new FormatInfo(3, 9);
        assertEquals(3, fi.getMin());
        assertEquals(9, fi.getMax());
        // defaults for booleans
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void fourArgConstructor_setsAllFields() {
        FormatInfo fi = new FormatInfo(1, 2, false, false);
        assertEquals(1, fi.getMin());
        assertEquals(2, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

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

    @Test
    public void equalsAndHashCode_consistency() {
        FormatInfo a = new FormatInfo(5, 15, true, false);
        FormatInfo b = new FormatInfo(5, 15, true, false);
        FormatInfo c = new FormatInfo(5, 15, false, false);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        // hashCodes may collide by chance, but inequality is enough for the test
    }

    @Test
    public void toString_containsAllFields() {
        FormatInfo fi = new FormatInfo(7, 13, false, true);
        String s = fi.toString();
        assertThat(s, containsString("7"));
        assertThat(s, containsString("13"));
        assertThat(s, containsString("false"));
        assertThat(s, containsString("true"));
        assertTrue(s.startsWith("FormatInfo("));
    }

    /* ----------------------------------------------------------------------
     *  3. valueOf parsing – normal cases
     * ---------------------------------------------------------------------- */

    @Test
    public void valueOf_simpleMinOnly() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_onlyMaxPart() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_minAndMax() {
        FormatInfo fi = FormatInfo.valueOf("5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMinMakesLeftPadFalse() {
        FormatInfo fi = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi.getMin());               // absolute value
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftPad());                // negative min disables left pad
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMaxMakesLeftTruncateFalse() {
        FormatInfo fi = FormatInfo.valueOf("5.-7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());               // absolute value
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());           // negative max disables left truncate
    }

    @Test
    public void valueOf_bothNegative() {
        FormatInfo fi = FormatInfo.valueOf("-5.-7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_zeroValues() {
        FormatInfo fi = FormatInfo.valueOf("0.0");
        assertEquals(0, fi.getMin());
        assertEquals(0, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    /* ----------------------------------------------------------------------
     *  4. valueOf edge cases and exception handling
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void valueOf_nullString_throwsNPE() {
        FormatInfo.valueOf(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_stringEndsWithDot_throwsIllegalArgumentException() {
        FormatInfo.valueOf("5.");
    }

    @Test
    public void valueOf_emptyString_returnsDefaults() {
        FormatInfo fi = FormatInfo.valueOf("");
        // No min or max parsed → defaults remain
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test(expected = NumberFormatException.class)
    public void valueOf_nonNumeric_throwsNumberFormatException() {
        FormatInfo.valueOf("abc.def");
    }

    @Test(expected = NumberFormatException.class)
    public void valueOf_numericOverflow_throwsNumberFormatException() {
        // Integer.MAX_VALUE + 1 will overflow the parser
        FormatInfo.valueOf("2147483648");
    }

    /* ----------------------------------------------------------------------
     *  5. Additional sanity checks for equals with non‑FormatInfo objects
     * ---------------------------------------------------------------------- */

    @Test
    public void equals_returnsFalseForDifferentClass() {
        FormatInfo fi = new FormatInfo();
        assertFalse(fi.equals("some string"));
    }

    @Test
    public void equals_isReflexive() {
        FormatInfo fi = new FormatInfo(1, 2, true, true);
        assertTrue(fi.equals(fi));
    }

    @Test
    public void equals_isSymmetric() {
        FormatInfo a = new FormatInfo(1, 2, true, false);
        FormatInfo b = new FormatInfo(1, 2, true, false);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equals_isTransitive() {
        FormatInfo a = new FormatInfo(1, 2, false, true);
        FormatInfo b = new FormatInfo(1, 2, false, true);
        FormatInfo c = new FormatInfo(1, 2, false, true);
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }
}
