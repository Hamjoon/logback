package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    // -------------------------------------------------------------------------
    // Constructor tests
    // -------------------------------------------------------------------------

    @Test
    public void defaultConstructor_initializesWithDefaults() {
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
        // flags should retain default values
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void fourArgConstructor_setsAllFields() {
        FormatInfo fi = new FormatInfo(2, 8, false, false);
        assertEquals(2, fi.getMin());
        assertEquals(8, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    // -------------------------------------------------------------------------
    // Getter / Setter tests
    // -------------------------------------------------------------------------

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

    // -------------------------------------------------------------------------
    // valueOf parsing tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void valueOf_nullString_throwsNPE() {
        FormatInfo.valueOf(null);
    }

    @Test
    public void valueOf_stringEndingWithDot_throwsIllegalArgumentException() {
        try {
            FormatInfo.valueOf("5.");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("should not end with '.'"));
        }
    }

    @Test
    public void valueOf_onlyMinPositive_setsMinOnly() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_onlyMinNegative_setsMinAndLeftPadFalse() {
        FormatInfo fi = FormatInfo.valueOf("-5");
        assertEquals(5, fi.getMin()); // absolute value
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_dotPrefix_setsOnlyMax() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_dotPrefixWithNegativeMax_setsMaxAndLeftTruncateFalse() {
        FormatInfo fi = FormatInfo.valueOf(".-7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax()); // absolute value
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_minAndMaxPositive_setsBoth() {
        FormatInfo fi = FormatInfo.valueOf("5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMinPositiveMax_setsMinAndLeftPadFalse() {
        FormatInfo fi = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_positiveMinNegativeMax_setsMaxAndLeftTruncateFalse() {
        FormatInfo fi = FormatInfo.valueOf("5.-7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMinAndMax_setsBothFlagsFalse() {
        FormatInfo fi = FormatInfo.valueOf("-5.-7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    // -------------------------------------------------------------------------
    // equals, hashCode and toString tests
    // -------------------------------------------------------------------------

    @Test
    public void equals_reflexive() {
        FormatInfo fi = new FormatInfo(1, 2, true, true);
        assertTrue(fi.equals(fi));
    }

    @Test
    public void equals_symmetricAndConsistent() {
        FormatInfo a = new FormatInfo(3, 4, false, true);
        FormatInfo b = new FormatInfo(3, 4, false, true);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equals_returnsFalseForDifferentValues() {
        FormatInfo base = new FormatInfo(1, 2, true, true);
        assertFalse(base.equals(new FormatInfo(9, 2, true, true))); // different min
        assertFalse(base.equals(new FormatInfo(1, 9, true, true))); // different max
        assertFalse(base.equals(new FormatInfo(1, 2, false, true))); // different leftPad
        assertFalse(base.equals(new FormatInfo(1, 2, true, false))); // different leftTruncate
    }

    @Test
    public void equals_returnsFalseWhenComparedToNullOrOtherClass() {
        FormatInfo fi = new FormatInfo();
        assertFalse(fi.equals(null));
        assertFalse(fi.equals("some string"));
    }

    @Test
    public void hashCode_isConsistentWithEquals() {
        FormatInfo x = new FormatInfo(10, 20, false, false);
        FormatInfo y = new FormatInfo(10, 20, false, false);
        assertEquals(x, y);
        assertEquals(x.hashCode(), y.hashCode());
    }

    @Test
    public void toString_containsAllFields() {
        FormatInfo fi = new FormatInfo(-3, 8, false, true);
        String s = fi.toString();
        assertThat(s, startsWith("FormatInfo("));
        assertThat(s, containsString(String.valueOf(fi.getMin())));
        assertThat(s, containsString(String.valueOf(fi.getMax())));
        assertThat(s, containsString(String.valueOf(fi.isLeftPad())));
        assertThat(s, containsString(String.valueOf(fi.isLeftTruncate())));
        assertThat(s, endsWith(")"));
    }
}
