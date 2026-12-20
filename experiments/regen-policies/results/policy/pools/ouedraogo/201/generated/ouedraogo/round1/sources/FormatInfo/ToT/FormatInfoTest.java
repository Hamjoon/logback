package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    /* --------------------------------------------------------------
     *  Constructor tests
     * -------------------------------------------------------------- */

    @Test
    public void defaultConstructor_initializesFieldsToDefaults() {
        FormatInfo fi = new FormatInfo();
        assertThat(fi.getMin(), is(Integer.MIN_VALUE));
        assertThat(fi.getMax(), is(Integer.MAX_VALUE));
        assertThat(fi.isLeftPad(), is(true));
        assertThat(fi.isLeftTruncate(), is(true));
    }

    @Test
    public void twoArgConstructor_setsMinAndMax_only() {
        FormatInfo fi = new FormatInfo(5, 10);
        assertThat(fi.getMin(), is(5));
        assertThat(fi.getMax(), is(10));
        // the boolean flags retain their default values
        assertThat(fi.isLeftPad(), is(true));
        assertThat(fi.isLeftTruncate(), is(true));
    }

    @Test
    public void fullConstructor_setsAllFields() {
        FormatInfo fi = new FormatInfo(3, 8, false, false);
        assertThat(fi.getMin(), is(3));
        assertThat(fi.getMax(), is(8));
        assertThat(fi.isLeftPad(), is(false));
        assertThat(fi.isLeftTruncate(), is(false));
    }

    /* --------------------------------------------------------------
     *  valueOf(String) parsing tests
     * -------------------------------------------------------------- */

    @Test
    public void valueOf_parsesSimplePositiveMin() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertThat(fi.getMin(), is(5));
        assertThat(fi.getMax(), is(Integer.MAX_VALUE));
        assertThat(fi.isLeftPad(), is(true));
        assertThat(fi.isLeftTruncate(), is(true));
    }

    @Test
    public void valueOf_parsesNegativeMinTurnsOffLeftPad() {
        FormatInfo fi = FormatInfo.valueOf("-5");
        assertThat(fi.getMin(), is(5));               // absolute value
        assertThat(fi.isLeftPad(), is(false));        // sign flips the flag
        assertThat(fi.getMax(), is(Integer.MAX_VALUE));
        assertThat(fi.isLeftTruncate(), is(true));
    }

    @Test
    public void valueOf_parsesOnlyMaxWhenDotIsFirst() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertThat(fi.getMin(), is(Integer.MIN_VALUE));
        assertThat(fi.getMax(), is(7));
        assertThat(fi.isLeftPad(), is(true));
        assertThat(fi.isLeftTruncate(), is(true));
    }

    @Test
    public void valueOf_parsesNegativeMaxTurnsOffLeftTruncate() {
        FormatInfo fi = FormatInfo.valueOf("5.-7");
        assertThat(fi.getMin(), is(5));
        assertThat(fi.getMax(), is(7));                // absolute value
        assertThat(fi.isLeftPad(), is(true));
        assertThat(fi.isLeftTruncate(), is(false));   // sign flips the flag
    }

    @Test
    public void valueOf_parsesBothNegativeSigns() {
        FormatInfo fi = FormatInfo.valueOf("-5.-7");
        assertThat(fi.getMin(), is(5));
        assertThat(fi.getMax(), is(7));
        assertThat(fi.isLeftPad(), is(false));
        assertThat(fi.isLeftTruncate(), is(false));
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_throwsWhenStringEndsWithDot() {
        FormatInfo.valueOf("5.");
    }

    @Test(expected = NullPointerException.class)
    public void valueOf_throwsWhenArgumentIsNull() {
        FormatInfo.valueOf(null);
    }

    @Test
    public void valueOf_handlesEmptyStringReturningDefaults() {
        FormatInfo fi = FormatInfo.valueOf("");
        assertThat(fi.getMin(), is(Integer.MIN_VALUE));
        assertThat(fi.getMax(), is(Integer.MAX_VALUE));
        assertThat(fi.isLeftPad(), is(true));
        assertThat(fi.isLeftTruncate(), is(true));
    }

    @Test
    public void valueOf_parsesLargeNumbersCorrectly() {
        FormatInfo fi = FormatInfo.valueOf("2147483647.-2147483646");
        assertThat(fi.getMin(), is(Integer.MAX_VALUE));
        assertThat(fi.getMax(), is(2147483646));
        assertThat(fi.isLeftPad(), is(true));
        assertThat(fi.isLeftTruncate(), is(false));
    }

    /* --------------------------------------------------------------
     *  Getter / Setter tests
     * -------------------------------------------------------------- */

    @Test
    public void setters_modifyStateAsExpected() {
        FormatInfo fi = new FormatInfo();
        fi.setMin(12);
        fi.setMax(34);
        fi.setLeftPad(false);
        fi.setLeftTruncate(false);

        assertThat(fi.getMin(), is(12));
        assertThat(fi.getMax(), is(34));
        assertThat(fi.isLeftPad(), is(false));
        assertThat(fi.isLeftTruncate(), is(false));
    }

    /* --------------------------------------------------------------
     *  equals() and hashCode() contract tests
     * -------------------------------------------------------------- */

    @Test
    public void equals_isReflexiveSymmetricAndTransitive() {
        FormatInfo a = new FormatInfo(1, 2, true, false);
        FormatInfo b = new FormatInfo(1, 2, true, false);
        FormatInfo c = new FormatInfo(1, 2, true, false);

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

        // null comparison
        assertFalse(a.equals(null));
    }

    @Test
    public void equals_returnsFalseForDifferentValues() {
        FormatInfo base = new FormatInfo(1, 2, true, true);
        assertFalse(base.equals(new FormatInfo(9, 2, true, true)));   // different min
        assertFalse(base.equals(new FormatInfo(1, 9, true, true)));   // different max
        assertFalse(base.equals(new FormatInfo(1, 2, false, true)));  // different leftPad
        assertFalse(base.equals(new FormatInfo(1, 2, true, false)));  // different leftTruncate
        assertFalse(base.equals("not a FormatInfo"));
    }

    @Test
    public void hashCode_isConsistentWithEquals() {
        FormatInfo a = new FormatInfo(3, 4, false, true);
        FormatInfo b = new FormatInfo(3, 4, false, true);
        FormatInfo c = new FormatInfo(3, 4, true, true);

        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a.hashCode(), c.hashCode());
    }

    /* --------------------------------------------------------------
     *  toString() test
     * -------------------------------------------------------------- */

    @Test
    public void toString_includesAllFieldValues() {
        FormatInfo fi = new FormatInfo(7, 9, false, true);
        String expected = "FormatInfo(7, 9, false, true)";
        assertEquals(expected, fi.toString());
    }
}
