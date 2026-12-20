package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    // -------------------------------------------------------------------------
    // Constructors and basic getters / setters
    // -------------------------------------------------------------------------

    @Test
    public void defaultConstructor_initializesFieldsToDefaults() {
        FormatInfo fi = new FormatInfo();
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void twoArgConstructor_setsMinAndMax_leavesFlagsTrue() {
        FormatInfo fi = new FormatInfo(10, 20);
        assertEquals(10, fi.getMin());
        assertEquals(20, fi.getMax());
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
    public void settersUpdateCorrespondingFields() {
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

    // -------------------------------------------------------------------------
    // valueOf parsing
    // -------------------------------------------------------------------------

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
        assertEquals(5, fi.getMin()); // absolute value
        assertTrue(fi.isLeftPad() == false);
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_parsesOnlyMaxPositive() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_parsesOnlyMaxNegative_setsLeftTruncateFalse() {
        FormatInfo fi = FormatInfo.valueOf(".-8");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(8, fi.getMax()); // absolute value
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_parsesMinAndMaxBothPositive() {
        FormatInfo fi = FormatInfo.valueOf("5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_parsesMinNegativeAndMaxPositive() {
        FormatInfo fi = FormatInfo.valueOf("-5.9");
        assertEquals(5, fi.getMin());
        assertFalse(fi.isLeftPad());
        assertEquals(9, fi.getMax());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_parsesMinPositiveAndMaxNegative() {
        FormatInfo fi = FormatInfo.valueOf("6.-3");
        assertEquals(6, fi.getMin());
        assertTrue(fi.isLeftPad());
        assertEquals(3, fi.getMax());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_parsesBothNegative_setsBothFlagsFalse() {
        FormatInfo fi = FormatInfo.valueOf("-4.-2");
        assertEquals(4, fi.getMin());
        assertFalse(fi.isLeftPad());
        assertEquals(2, fi.getMax());
        assertFalse(fi.isLeftTruncate());
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_throwsWhenStringEndsWithDot() {
        FormatInfo.valueOf("5.");
    }

    @Test(expected = NullPointerException.class)
    public void valueOf_throwsWhenStringIsNull() {
        FormatInfo.valueOf(null);
    }

    // -------------------------------------------------------------------------
    // equals, hashCode and toString
    // -------------------------------------------------------------------------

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
        FormatInfo a = new FormatInfo(3, 4, false, true);
        FormatInfo b = new FormatInfo(3, 4, false, true);
        FormatInfo c = new FormatInfo(3, 4, false, true);
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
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
    public void equals_returnsFalseForNullOrOtherClass() {
        FormatInfo fi = new FormatInfo();
        assertFalse(fi.equals(null));
        assertFalse(fi.equals("some string"));
    }

    @Test
    public void hashCode_consistentWithEquals() {
        FormatInfo a = new FormatInfo(5, 10, false, true);
        FormatInfo b = new FormatInfo(5, 10, false, true);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_changesWhenFieldsChange() {
        FormatInfo fi = new FormatInfo(1, 2, true, true);
        int originalHash = fi.hashCode();
        fi.setMin(99);
        assertNotEquals(originalHash, fi.hashCode());
    }

    @Test
    public void toString_containsAllFields() {
        FormatInfo fi = new FormatInfo(3, 8, false, true);
        String str = fi.toString();
        assertThat(str, allOf(
                containsString("FormatInfo"),
                containsString("3"),
                containsString("8"),
                containsString("false"),
                containsString("true")
        ));
        // Exact format check
        assertEquals("FormatInfo(3, 8, false, true)", str);
    }
}
