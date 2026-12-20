package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    /* ----------------------------------------------------------------------
     * 1.  Public API extraction (for reference)
     * ----------------------------------------------------------------------
     *
     * Constructors:
     *   FormatInfo()
     *   FormatInfo(int min, int max)
     *   FormatInfo(int min, int max, boolean leftPad, boolean leftTruncate)
     *
     * Static factory:
     *   static FormatInfo valueOf(String str) throws IllegalArgumentException
     *
     * Getters / Setters:
     *   boolean isLeftPad()
     *   void setLeftPad(boolean leftAlign)
     *   int getMax()
     *   void setMax(int max)
     *   int getMin()
     *   void setMin(int min)
     *   boolean isLeftTruncate()
     *   void setLeftTruncate(boolean leftTruncate)
     *
     * Object contract:
     *   boolean equals(Object o)
     *   int hashCode()
     *   String toString()
     */

    /* ----------------------------------------------------------------------
     * 2.  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void defaultConstructor_initialState() {
        FormatInfo fi = new FormatInfo();
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void twoArgConstructor_setsFields() {
        FormatInfo fi = new FormatInfo(3, 9);
        assertEquals(3, fi.getMin());
        assertEquals(9, fi.getMax());
        // defaults for flags
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void fullConstructor_setsAllFields() {
        FormatInfo fi = new FormatInfo(1, 2, false, false);
        assertEquals(1, fi.getMin());
        assertEquals(2, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void gettersAndSetters_work() {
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
    public void equalsAndHashCode_consistent() {
        FormatInfo a = new FormatInfo(5, 7, true, false);
        FormatInfo b = new FormatInfo(5, 7, true, false);
        FormatInfo c = new FormatInfo(5, 7, false, false);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        assertFalse(a.equals(c));
        assertNotEquals(a.hashCode(), c.hashCode());

        // compare with null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void toString_containsAllFields() {
        FormatInfo fi = new FormatInfo(3, 8, false, true);
        String s = fi.toString();
        assertThat(s, allOf(
                containsString("3"),
                containsString("8"),
                containsString("false"),
                containsString("true")
        ));
        assertTrue(s.startsWith("FormatInfo("));
        assertTrue(s.endsWith(")"));
    }

    /* ----------------------------------------------------------------------
     * 3.  Edge‑case and exception tests for valueOf(String)
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void valueOf_nullString_throwsNPE() {
        FormatInfo.valueOf(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_endsWithDot_throwsIAE() {
        FormatInfo.valueOf("5.");
    }

    @Test
    public void valueOf_simpleNumber_setsMinOnly() {
        FormatInfo fi = FormatInfo.valueOf("12");
        assertEquals(12, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());          // positive min → leftPad stays true
        assertTrue(fi.isLeftTruncate());     // max unchanged → default true
    }

    @Test
    public void valueOf_negativeMin_setsLeftPadFalse() {
        FormatInfo fi = FormatInfo.valueOf("-15");
        // negative min becomes positive stored value, leftPad false
        assertEquals(15, fi.getMin());
        assertTrue(fi.isLeftPad() == false);
        assertEquals(Integer.MAX_VALUE, fi.getMax());
    }

    @Test
    public void valueOf_dotOnlyMax_setsMaxOnly() {
        FormatInfo fi = FormatInfo.valueOf(".9");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(9, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMax_setsLeftTruncateFalse() {
        FormatInfo fi = FormatInfo.valueOf("4.-6");
        assertEquals(4, fi.getMin());
        assertEquals(6, fi.getMax());          // stored as absolute value
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());      // because max was negative
    }

    @Test
    public void valueOf_combinedPositive_setsBoth() {
        FormatInfo fi = FormatInfo.valueOf("3.5");
        assertEquals(3, fi.getMin());
        assertEquals(5, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_combinedNegativeMinAndMax_setsBothFlagsFalse() {
        FormatInfo fi = FormatInfo.valueOf("-2.-8");
        assertEquals(2, fi.getMin());
        assertEquals(8, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_emptyString_returnsDefaults() {
        FormatInfo fi = FormatInfo.valueOf("");
        // No min or max parts → defaults remain untouched
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test(expected = NumberFormatException.class)
    public void valueOf_invalidNumber_throwsNumberFormatException() {
        // The implementation uses Integer.parseInt, which throws NFE for non‑numeric input
        FormatInfo.valueOf("abc.def");
    }

    /* ----------------------------------------------------------------------
     * 4.  Additional sanity checks (hashCode/equals contract with toString)
     * ---------------------------------------------------------------------- */

    @Test
    public void equalsHashCode_toString_consistency() {
        FormatInfo fi1 = new FormatInfo(2, 4, true, false);
        FormatInfo fi2 = new FormatInfo(2, 4, true, false);
        assertEquals(fi1, fi2);
        assertEquals(fi1.hashCode(), fi2.hashCode());

        // Changing any field changes toString representation
        FormatInfo fi3 = new FormatInfo(2, 4, false, false);
        assertNotEquals(fi1, fi3);
        assertNotEquals(fi1.toString(), fi3.toString());
    }
}
