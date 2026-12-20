package ch.qos.logback.core.pattern;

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
    public void testConstructorWithMinMax() {
        FormatInfo fi = new FormatInfo(3, 9);
        assertEquals(3, fi.getMin());
        assertEquals(9, fi.getMax());
        // defaults for padding/truncation
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testConstructorWithAllParameters() {
        FormatInfo fi = new FormatInfo(1, 2, false, false);
        assertEquals(1, fi.getMin());
        assertEquals(2, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void testSettersAndGetters() {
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
    public void testValueOfOnlyMinPositive() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void testValueOfOnlyMinNegative() {
        FormatInfo fi = FormatInfo.valueOf("-5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertFalse(fi.isLeftPad());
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
    public void testValueOfOnlyMaxNegative() {
        FormatInfo fi = FormatInfo.valueOf(".-7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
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
    public void testValueOfMinNegativeMaxNegative() {
        FormatInfo fi = FormatInfo.valueOf("-5.-7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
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
    public void testValueOfNullThrowsNPE() {
        try {
            FormatInfo.valueOf(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            assertEquals("Argument cannot be null", e.getMessage());
        }
    }

    @Test
    public void testValueOfTrailingDotThrowsIAE() {
        try {
            FormatInfo.valueOf("5.");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("should not end with '.'"));
        }
    }

    @Test
    public void testEqualsAndHashCode() {
        FormatInfo a = new FormatInfo(3, 8, true, false);
        FormatInfo b = new FormatInfo(3, 8, true, false);
        FormatInfo c = new FormatInfo(3, 8, false, false);

        // reflexive
        assertTrue(a.equals(a));
        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        // transitive
        FormatInfo d = new FormatInfo(3, 8, true, false);
        assertTrue(a.equals(b));
        assertTrue(b.equals(d));
        assertTrue(a.equals(d));

        // inequality
        assertFalse(a.equals(c));
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));

        // hashCode contract
        assertEquals(a.hashCode(), b.hashCode());
        // different objects may have different hashCodes
        // (not a strict requirement but we verify they are not accidentally equal)
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    @Test
    public void testToString() {
        FormatInfo fi = new FormatInfo(1, 2, false, true);
        String expected = "FormatInfo(1, 2, false, true)";
        assertEquals(expected, fi.toString());
    }
}
