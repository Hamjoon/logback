package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    /* ----------------------------------------------------------------------
     *  List of public methods (signatures) in FormatInfo
     * ---------------------------------------------------------------------- */
    // public FormatInfo()
    // public FormatInfo(int min, int max)
    // public FormatInfo(int min, int max, boolean leftPad, boolean leftTruncate)
    // public static FormatInfo valueOf(String str) throws IllegalArgumentException
    // public boolean isLeftPad()
    // public void setLeftPad(boolean leftAlign)
    // public int getMax()
    // public void setMax(int max)
    // public int getMin()
    // public void setMin(int min)
    // public boolean isLeftTruncate()
    // public void setLeftTruncate(boolean leftTruncate)
    // public boolean equals(Object o)
    // public int hashCode()
    // public String toString()

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructor() {
        FormatInfo fi = new FormatInfo();
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testTwoArgConstructor() {
        FormatInfo fi = new FormatInfo(10, 20);
        assertEquals(10, fi.getMin());
        assertEquals(20, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testFullConstructor() {
        FormatInfo fi = new FormatInfo(1, 2, false, false);
        assertEquals(1, fi.getMin());
        assertEquals(2, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void testGettersAndSetters() {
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

    @Test
    public void testEqualsAndHashCode() {
        FormatInfo a = new FormatInfo(3, 7, true, false);
        FormatInfo b = new FormatInfo(3, 7, true, false);
        FormatInfo c = new FormatInfo(3, 7, false, false);

        // equality
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // inequality
        assertFalse(a.equals(c));
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    @Test
    public void testToString() {
        FormatInfo fi = new FormatInfo(4, 9, false, true);
        String expected = "FormatInfo(4, 9, false, true)";
        assertEquals(expected, fi.toString());
    }

    /* ----------------------------------------------------------------------
     *  Tests for the static factory method valueOf(String)
     * ---------------------------------------------------------------------- */

    @Test
    public void testValueOfSimpleNumber() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfDotOnlyMax() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin()); // unchanged from default
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfMinAndMax() {
        FormatInfo fi = FormatInfo.valueOf("5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfNegativeMin() {
        FormatInfo fi = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi.getMin());          // absolute value
        assertFalse(fi.isLeftPad());           // leftPad becomes false
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfNegativeMax() {
        FormatInfo fi = FormatInfo.valueOf("5.-7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());           // absolute value
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());      // leftTruncate becomes false
    }

    @Test
    public void testValueOfBothNegative() {
        FormatInfo fi = FormatInfo.valueOf("-5.-7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfEmptyString() {
        FormatInfo fi = FormatInfo.valueOf("");
        // No parts are parsed, defaults remain
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case and exception tests for valueOf
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testValueOfNullString() {
        FormatInfo.valueOf(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfEndsWithDot() {
        FormatInfo.valueOf("5.");
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfJustDot() {
        // "." triggers the same check (dot at position 0 and length 1)
        FormatInfo.valueOf(".");
    }

    @Test(expected = NumberFormatException.class)
    public void testValueOfNonNumeric() {
        FormatInfo.valueOf("a.b");
    }

    @Test(expected = NumberFormatException.class)
    public void testValueOfBadMinNumber() {
        FormatInfo.valueOf("12a.5");
    }

    @Test(expected = NumberFormatException.class)
    public void testValueOfBadMaxNumber() {
        FormatInfo.valueOf("5.3b");
    }
}
