package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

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
        // defaults for booleans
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

    @Test(expected = NullPointerException.class)
    public void testValueOfNullThrowsNPE() {
        FormatInfo.valueOf(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testValueOfEndsWithDotThrowsIAE() {
        FormatInfo.valueOf("5.");
    }

    @Test
    public void testValueOfEmptyStringReturnsDefaults() {
        FormatInfo fi = FormatInfo.valueOf("");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfOnlyPositiveMin() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfOnlyNegativeMin() {
        FormatInfo fi = FormatInfo.valueOf("-5");
        assertEquals(5, fi.getMin()); // absolute value
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfOnlyPositiveMax() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfOnlyNegativeMax() {
        FormatInfo fi = FormatInfo.valueOf(".-7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax()); // absolute value
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfBothPositive() {
        FormatInfo fi = FormatInfo.valueOf("5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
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
    public void testValueOfMixedSigns() {
        // negative min, positive max
        FormatInfo fi = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());

        // positive min, negative max
        fi = FormatInfo.valueOf("5.-7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void testSettersAffectState() {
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

    @Test
    public void testEqualsAndHashCode() {
        FormatInfo a = new FormatInfo(1, 2, true, false);
        FormatInfo b = new FormatInfo(1, 2, true, false);
        FormatInfo c = new FormatInfo(1, 2, true, false);
        FormatInfo different = new FormatInfo(1, 2, false, false);

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // consistency
        assertTrue(a.equals(b));
        assertTrue(a.equals(b));

        // inequality
        assertFalse(a.equals(different));
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));

        // hashCode contract
        assertEquals(a.hashCode(), b.hashCode());
        // different objects may have different hash codes
        assertNotEquals(a.hashCode(), different.hashCode());
    }

    @Test
    public void testToStringFormat() {
        FormatInfo fi = new FormatInfo(3, 4, false, true);
        String expected = "FormatInfo(3, 4, false, true)";
        assertEquals(expected, fi.toString());
    }

    @Test
    public void testEqualsWithDefaultInstances() {
        FormatInfo default1 = new FormatInfo();
        FormatInfo default2 = new FormatInfo();
        assertEquals(default1, default2);
        assertEquals(default1.hashCode(), default2.hashCode());
    }

    @Test
    public void testHashCodeDeterministic() {
        FormatInfo fi = new FormatInfo(10, 20, true, false);
        int first = fi.hashCode();
        int second = fi.hashCode();
        assertEquals(first, second);
    }

    @Test
    public void testValueOfComplexParsing() {
        // Complex string with leading zeroes and spaces (spaces are not trimmed by method)
        // Expect NumberFormatException for non-numeric characters
        try {
            FormatInfo.valueOf(" 5.7");
            fail("Expected NumberFormatException due to leading space");
        } catch (NumberFormatException e) {
            // expected
        }

        // Leading zeroes are fine
        FormatInfo fi = FormatInfo.valueOf("005.007");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }
}
