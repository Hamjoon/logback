package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    // ----------------------------------------------------------------------
    // List of public methods (extracted from FormatInfo)
    // ----------------------------------------------------------------------
    // FormatInfo()
    // FormatInfo(int min, int max)
    // FormatInfo(int min, int max, boolean leftPad, boolean leftTruncate)
    // static FormatInfo valueOf(String str) throws IllegalArgumentException
    // boolean isLeftPad()
    // void setLeftPad(boolean leftAlign)
    // int getMax()
    // void setMax(int max)
    // int getMin()
    // void setMin(int min)
    // boolean isLeftTruncate()
    // void setLeftTruncate(boolean leftTruncate)
    // boolean equals(Object o)
    // int hashCode()
    // String toString()

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------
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
        FormatInfo fi = new FormatInfo(5, 10);
        assertEquals(5, fi.getMin());
        assertEquals(10, fi.getMax());
        // defaults for pad/truncate remain true
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testFullConstructor() {
        FormatInfo fi = new FormatInfo(3, 8, false, false);
        assertEquals(3, fi.getMin());
        assertEquals(8, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void testSettersAndGetters() {
        FormatInfo fi = new FormatInfo();
        fi.setMin(7);
        fi.setMax(15);
        fi.setLeftPad(false);
        fi.setLeftTruncate(false);

        assertEquals(7, fi.getMin());
        assertEquals(15, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void testEqualsAndHashCode() {
        FormatInfo a = new FormatInfo(2, 4, true, false);
        FormatInfo b = new FormatInfo(2, 4, true, false);
        FormatInfo c = new FormatInfo(2, 4, false, false);

        // reflexive
        assertTrue(a.equals(a));
        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        // transitive not needed here
        // inequality
        assertFalse(a.equals(c));
        // null and different type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));

        // hashCode contract
        assertEquals(a.hashCode(), b.hashCode());
        // different objects may have different hash codes
        // (not required to be different, but highly likely)
    }

    @Test
    public void testToString() {
        FormatInfo fi = new FormatInfo(1, 2, false, true);
        String expected = "FormatInfo(1, 2, false, true)";
        assertEquals(expected, fi.toString());
    }

    // ----------------------------------------------------------------------
    // Tests for static valueOf method – normal cases
    // ----------------------------------------------------------------------
    @Test
    public void testValueOfOnlyMinPositive() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfOnlyMaxPositive() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfMinAndMaxPositive() {
        FormatInfo fi = FormatInfo.valueOf("5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfNegativeMin() {
        FormatInfo fi = FormatInfo.valueOf("-5.7");
        // negative min should be stored as absolute value and leftPad false
        assertEquals(5, fi.getMin());
        assertFalse(fi.isLeftPad());
        // max remains positive
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfNegativeMax() {
        FormatInfo fi = FormatInfo.valueOf("5.-7");
        // min positive
        assertEquals(5, fi.getMin());
        // max stored as absolute value and leftTruncate false
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftTruncate());
        assertTrue(fi.isLeftPad());
    }

    @Test
    public void testValueOfBothNegative() {
        FormatInfo fi = FormatInfo.valueOf("-5.-9");
        assertEquals(5, fi.getMin());
        assertEquals(9, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    // ----------------------------------------------------------------------
    // Edge cases and exception handling for valueOf
    // ----------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testValueOfNullString() {
        FormatInfo.valueOf(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfEndsWithDot() {
        FormatInfo.valueOf("5.");
    }

    @Test(expected = NumberFormatException.class)
    public void testValueOfNonNumericMin() {
        FormatInfo.valueOf("abc.5");
    }

    @Test(expected = NumberFormatException.class)
    public void testValueOfNonNumericMax() {
        FormatInfo.valueOf("5.xyz");
    }

    @Test
    public void testValueOfEmptyString() {
        // Empty string results in default values because both parts are empty
        FormatInfo fi = FormatInfo.valueOf("");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfDotOnly() {
        // "." splits into two empty parts – both minPart and maxPart are empty strings
        FormatInfo fi = FormatInfo.valueOf(".");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    // ----------------------------------------------------------------------
    // Additional consistency checks
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsConsistencyWithDifferentObjects() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(1, 2, true, true);
        FormatInfo c = new FormatInfo(1, 2, true, false);

        assertTrue(a.equals(b));
        assertFalse(a.equals(c));
        // hashCode must be equal for equal objects
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDeterministic() {
        FormatInfo fi = new FormatInfo(3, 6, false, true);
        int first = fi.hashCode();
        int second = fi.hashCode();
        assertEquals(first, second);
    }
}
