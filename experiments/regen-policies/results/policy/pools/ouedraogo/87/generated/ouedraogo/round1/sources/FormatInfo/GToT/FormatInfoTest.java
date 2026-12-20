package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfoTest {

    /* --------------------------------------------------------------
     *  Constructors and basic getters / setters
     * -------------------------------------------------------------- */

    @Test
    public void defaultConstructor_initialState() {
        FormatInfo fi = new FormatInfo();
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void constructorWithMinMax_initialState() {
        FormatInfo fi = new FormatInfo(3, 10);
        assertEquals(3, fi.getMin());
        assertEquals(10, fi.getMax());
        // defaults for paddings
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void fullConstructor_initialState() {
        FormatInfo fi = new FormatInfo(1, 2, false, false);
        assertEquals(1, fi.getMin());
        assertEquals(2, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void settersChangeState() {
        FormatInfo fi = new FormatInfo();
        fi.setMin(7);
        fi.setMax(12);
        fi.setLeftPad(false);
        fi.setLeftTruncate(false);

        assertEquals(7, fi.getMin());
        assertEquals(12, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    /* --------------------------------------------------------------
     *  valueOf(String) – normal parsing
     * -------------------------------------------------------------- */

    @Test
    public void valueOf_simpleNumber() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMinTurnsOffLeftPad() {
        FormatInfo fi = FormatInfo.valueOf("-5");
        assertEquals(5, fi.getMin());
        assertTrue(fi.isLeftPad() == false);
        assertEquals(Integer.MAX_VALUE, fi.getMax());
    }

    @Test
    public void valueOf_dotOnlyParsesMax() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_negativeMaxTurnsOffLeftTruncate() {
        FormatInfo fi = FormatInfo.valueOf("5.-7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertFalse(fi.isLeftTruncate());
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
    public void valueOf_minAndMax() {
        FormatInfo fi = FormatInfo.valueOf("5.7");
        assertEquals(5, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_emptyStringKeepsDefaults() {
        FormatInfo fi = FormatInfo.valueOf("");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    /* --------------------------------------------------------------
     *  valueOf(String) – error handling / edge cases
     * -------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void valueOf_nullString_throwsNPE() {
        FormatInfo.valueOf(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void valueOf_endsWithDot_throwsIAE() {
        FormatInfo.valueOf("5.");
    }

    @Test(expected = NumberFormatException.class)
    public void valueOf_invalidNumber_throwsNFE() {
        FormatInfo.valueOf("abc");
    }

    @Test(expected = NumberFormatException.class)
    public void valueOf_invalidMax_throwsNFE() {
        FormatInfo.valueOf("5.xyz");
    }

    @Test
    public void valueOf_largeNumbers() {
        // values close to Integer limits
        String s = Integer.MAX_VALUE + "." + Integer.MAX_VALUE;
        FormatInfo fi = FormatInfo.valueOf(s);
        assertEquals(Integer.MAX_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
    }

    /* --------------------------------------------------------------
     *  equals() and hashCode()
     * -------------------------------------------------------------- */

    @Test
    public void equals_sameObject_true() {
        FormatInfo fi = new FormatInfo(1, 2, true, false);
        assertTrue(fi.equals(fi));
    }

    @Test
    public void equals_equalObjects_true() {
        FormatInfo a = new FormatInfo(1, 2, true, false);
        FormatInfo b = new FormatInfo(1, 2, true, false);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void equals_differentMin_false() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(3, 2, true, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentMax_false() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(1, 5, true, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentLeftPad_false() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(1, 2, false, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentLeftTruncate_false() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(1, 2, true, false);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_null_false() {
        FormatInfo fi = new FormatInfo();
        assertFalse(fi.equals(null));
    }

    @Test
    public void equals_otherClass_false() {
        FormatInfo fi = new FormatInfo();
        assertFalse(fi.equals("some string"));
    }

    @Test
    public void hashCode_consistency() {
        FormatInfo fi = new FormatInfo(4, 8, false, true);
        int first = fi.hashCode();
        int second = fi.hashCode();
        assertEquals(first, second);
    }

    /* --------------------------------------------------------------
     *  toString()
     * -------------------------------------------------------------- */

    @Test
    public void toString_containsAllFields() {
        FormatInfo fi = new FormatInfo(3, 9, false, true);
        String s = fi.toString();
        assertThat(s, allOf(
                startsWith("FormatInfo("),
                containsString("3"),
                containsString("9"),
                containsString("false"),
                containsString("true"),
                endsWith(")")));
    }
}
