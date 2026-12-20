package ch.qos.logback.core.pattern;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FormatInfoTest {

    /* ---------- Constructor and Getter/Setter tests ---------- */

    @Test
    public void defaultConstructor_ShouldInitializeWithDefaults() {
        FormatInfo fi = new FormatInfo();
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void twoArgConstructor_ShouldSetMinAndMaxOnly() {
        FormatInfo fi = new FormatInfo(3, 7);
        assertEquals(3, fi.getMin());
        assertEquals(7, fi.getMax());
        // leftPad and leftTruncate keep default values (true)
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void fullConstructor_ShouldSetAllFields() {
        FormatInfo fi = new FormatInfo(1, 2, false, false);
        assertEquals(1, fi.getMin());
        assertEquals(2, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void settersAndGetters_ShouldWorkCorrectly() {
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

    /* ---------- valueOf parsing tests ---------- */

    @Test
    public void valueOf_NullString_ShouldThrowNullPointerException() {
        try {
            FormatInfo.valueOf(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            assertEquals("Argument cannot be null", e.getMessage());
        }
    }

    @Test
    public void valueOf_EmptyString_ShouldReturnDefaults() {
        FormatInfo fi = FormatInfo.valueOf("");
        // No min or max parts → defaults stay unchanged
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_SimplePositiveMin_ShouldSetMinOnly() {
        FormatInfo fi = FormatInfo.valueOf("5");
        assertEquals(5, fi.getMin());
        assertEquals(Integer.MAX_VALUE, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_NegativeMin_ShouldFlipLeftPad() {
        FormatInfo fi = FormatInfo.valueOf("-5");
        assertEquals(5, fi.getMin()); // absolute value
        assertTrue(fi.isLeftPad() == false);
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_PositiveMaxOnly_ShouldSetMaxOnly() {
        FormatInfo fi = FormatInfo.valueOf(".7");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(7, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_NegativeMaxOnly_ShouldFlipLeftTruncate() {
        FormatInfo fi = FormatInfo.valueOf(".-9");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(9, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_BothPositive_ShouldSetBoth() {
        FormatInfo fi = FormatInfo.valueOf("3.8");
        assertEquals(3, fi.getMin());
        assertEquals(8, fi.getMax());
        assertTrue(fi.isLeftPad());
        assertTrue(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_BothNegative_ShouldFlipBothFlags() {
        FormatInfo fi = FormatInfo.valueOf("-4.-6");
        assertEquals(4, fi.getMin());
        assertEquals(6, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    @Test
    public void valueOf_MixedSigns_ShouldFlipCorrespondingFlags() {
        FormatInfo fi = FormatInfo.valueOf("-2.5");
        assertEquals(2, fi.getMin());
        assertEquals(5, fi.getMax());
        assertFalse(fi.isLeftPad());      // negative min flips leftPad
        assertTrue(fi.isLeftTruncate());  // positive max keeps leftTruncate true
    }

    @Test
    public void valueOf_TrailingDot_ShouldThrowIllegalArgumentException() {
        try {
            FormatInfo.valueOf("5.");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("should not end with '.'"));
        }
    }

    @Test
    public void valueOf_LeadingDotOnly_ShouldParseMaxOnly() {
        FormatInfo fi = FormatInfo.valueOf(".12");
        assertEquals(Integer.MIN_VALUE, fi.getMin());
        assertEquals(12, fi.getMax());
    }

    /* ---------- equals, hashCode and toString tests ---------- */

    @Test
    public void equals_SameInstance_ShouldReturnTrue() {
        FormatInfo fi = new FormatInfo(1, 2, true, false);
        assertTrue(fi.equals(fi));
    }

    @Test
    public void equals_EqualObjects_ShouldReturnTrue() {
        FormatInfo a = new FormatInfo(1, 2, true, false);
        FormatInfo b = new FormatInfo(1, 2, true, false);
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equals_DifferentMin_ShouldReturnFalse() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(3, 2, true, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_DifferentMax_ShouldReturnFalse() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(1, 5, true, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_DifferentLeftPad_ShouldReturnFalse() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(1, 2, false, true);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_DifferentLeftTruncate_ShouldReturnFalse() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(1, 2, true, false);
        assertFalse(a.equals(b));
    }

    @Test
    public void equals_NullOrOtherClass_ShouldReturnFalse() {
        FormatInfo fi = new FormatInfo();
        assertFalse(fi.equals(null));
        assertFalse(fi.equals("some string"));
    }

    @Test
    public void hashCode_EqualObjects_ShouldBeIdentical() {
        FormatInfo a = new FormatInfo(10, 20, false, true);
        FormatInfo b = new FormatInfo(10, 20, false, true);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void hashCode_DifferentObjects_ShouldUsuallyDiffer() {
        FormatInfo a = new FormatInfo(1, 2, true, true);
        FormatInfo b = new FormatInfo(2, 1, false, false);
        // Not a strict requirement, but a high probability they differ.
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void toString_ShouldContainAllFieldsInOrder() {
        FormatInfo fi = new FormatInfo(5, 9, false, true);
        String s = fi.toString();
        assertThat(s, Matchers.startsWith("FormatInfo("));
        assertThat(s, Matchers.containsString("5"));
        assertThat(s, Matchers.containsString("9"));
        assertThat(s, Matchers.containsString("false"));
        assertThat(s, Matchers.containsString("true"));
        assertThat(s, Matchers.endsWith(")"));
    }

    /* ---------- Additional behavioural checks ---------- */

    @Test
    public void valueOf_ComplexCombination_ShouldRespectAllRules() {
        // Input: negative min (flip leftPad), positive max, ensure defaults for untouched fields
        FormatInfo fi = FormatInfo.valueOf("-3.4");
        assertEquals(3, fi.getMin());          // absolute value
        assertEquals(4, fi.getMax());
        assertFalse(fi.isLeftPad());           // flipped because min was negative
        assertTrue(fi.isLeftTruncate());       // max positive → leftTruncate stays true
    }

    @Test
    public void equals_ConsistencyWithHashCode_AndToString() {
        FormatInfo original = new FormatInfo(7, 13, true, false);
        FormatInfo copy = new FormatInfo(7, 13, true, false);
        assertEquals(original, copy);
        assertEquals(original.hashCode(), copy.hashCode());
        assertEquals(original.toString(), copy.toString());
    }
}
