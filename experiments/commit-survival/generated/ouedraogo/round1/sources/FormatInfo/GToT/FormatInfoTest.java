package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    /* --------------------------------------------------------------------- */
    /*  Constructors                                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructor() {
        FormatInfo fi = new FormatInfo();
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testConstructorMinMax() {
        FormatInfo fi = new FormatInfo(5, 10);
        assertEquals(5, fi.getMin());
        assertEquals(10, fi.getMax());
        // defaults for booleans
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testConstructorAllFields() {
        FormatInfo fi = new FormatInfo(3, 8, false, false);
        assertEquals(3, fi.getMin());
        assertEquals(8, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    /* --------------------------------------------------------------------- */
    /*  valueOf(String) – normal and edge cases                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testValueOfSimpleNumber() {
        FormatInfo fi = FormatInfo.valueOf("7");
        assertEquals(7, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfOnlyMax() {
        FormatInfo fi = FormatInfo.valueOf(".9");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(9, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfMinAndMax() {
        FormatInfo fi = FormatInfo.valueOf("4.6");
        assertEquals(4, fi.getMin());
        assertEquals(6, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfNegativeMin() {
        FormatInfo fi = FormatInfo.valueOf("-5");
        assertEquals(5, fi.getMin());                 // absolute value
        assertFalse(fi.isLeftPad());                  // leftPad flipped
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfNegativeMax() {
        FormatInfo fi = FormatInfo.valueOf("3.-2");
        assertEquals(3, fi.getMin());
        assertEquals(2, fi.getMax());                 // absolute value
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());             // leftTruncate flipped
    }

    @Test
    public void testValueOfBothNegative() {
        FormatInfo fi = FormatInfo.valueOf("-4.-9");
        assertEquals(4, fi.getMin());
        assertEquals(9, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfEmptyStringReturnsDefaults() {
        FormatInfo fi = FormatInfo.valueOf("");
        // No numeric parts → defaults unchanged
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfEndsWithDot() {
        FormatInfo.valueOf("5.");
    }

    @Test(expected = NullPointerException.class)
    public void testValueOfNullArgument() {
        FormatInfo.valueOf(null);
    }

    @Test(expected = NumberFormatException.class)
    public void testValueOfInvalidNumber() {
        FormatInfo.valueOf("abc");
    }

    /* --------------------------------------------------------------------- */
    /*  Boolean property setters / getters                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testLeftPadSetterGetter() {
        FormatInfo fi = new FormatInfo();
        fi.setLeftPad(false);
        assertFalse(fi.isLeftPad());
        fi.setLeftPad(true);
        assertTrue(fi.isLeftPad());
    }

    @Test
    public void testLeftTruncateSetterGetter() {
        FormatInfo fi = new FormatInfo();
        fi.setLeftTruncate(false);
        assertFalse(fi.isLeftTruncate());
        fi.setLeftTruncate(true);
        assertTrue(fi.isLeftTruncate());
    }

    /* --------------------------------------------------------------------- */
    /*  Min / Max setters / getters                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMinSetterGetter() {
        FormatInfo fi = new FormatInfo();
        fi.setMin(12);
        assertEquals(12, fi.getMin());
    }

    @Test
    public void testMaxSetterGetter() {
        FormatInfo fi = new FormatInfo();
        fi.setMax(34);
        assertEquals(34, fi.getMax());
    }

    /* --------------------------------------------------------------------- */
    /*  equals() and hashCode()                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode() {
        FormatInfo a = new FormatInfo(1, 2, true, false);
        FormatInfo b = new FormatInfo(1, 2, true, false);
        FormatInfo c = new FormatInfo(1, 2, false, false);

        // reflexive, symmetric, transitive basics
        assertTrue(a.equals(a));
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertFalse(a.equals(c));

        // hashCode contract
        assertEquals(a.hashCode(), b.hashCode());
        // different objects may have different hashCodes
        assertNotEquals(a.hashCode(), c.hashCode());

        // compare with null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    /* --------------------------------------------------------------------- */
    /*  toString()                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToStringFormat() {
        FormatInfo fi = new FormatInfo(7, 9, false, true);
        String expected = "FormatInfo(7, 9, false, true)";
        assertEquals(expected, fi.toString());
    }
}
