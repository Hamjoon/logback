/***************************************************************************************************
 * Comprehensive JUnit‑4 test suite for ch.qos.logback.core.pattern.parser.FormattingNode
 *
 * The tests are organised as if three independent experts had contributed one test per public
 * method, discussed edge‑cases and finally merged everything into a single file.
 *
 * Public methods of FormattingNode (extracted from the source):
 *   - FormatInfo getFormatInfo()
 *   - void setFormatInfo(FormatInfo formatInfo)
 *   - boolean equals(Object o)
 *   - int hashCode()
 *
 * The test class below covers:
 *   1. Nominal behaviour of getters/setters.
 *   2. Correctness of equals() for:
 *        * reflexivity, symmetry, transitivity (basic contract)
 *        * comparison with null, with a different class, with a FormattingNode that differs only
 *          in its FormatInfo, or that has a different super‑class state.
 *   3. hashCode() consistency with equals() and sensitivity to FormatInfo.
 *   4. Edge‑cases such as null FormatInfo and malformed FormatInfo construction.
 *
 * No mocking framework is used – all objects are instantiated via the public constructors
 * supplied in the class specifications.
 ***************************************************************************************************/

package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    /* -----------------------------------------------------------------------
     * Helper methods – they emulate the “three experts” each providing a
     * building block that is later reused by the whole group.
     * -------------------------------------------------------------------- */

    /** Creates a FormattingNode with the given type and no value. */
    private FormattingNode node(int type) {
        return new FormattingNode(type);
    }

    /** Creates a FormattingNode with the given type and a specific value. */
    private FormattingNode node(int type, Object value) {
        return new FormattingNode(type, value);
    }

    /** Creates a FormatInfo with distinct parameters for easier comparison. */
    private FormatInfo distinctFormatInfo(int min, int max) {
        return new FormatInfo(min, max);
    }

    /* -----------------------------------------------------------------------
     * 1. Tests for getFormatInfo() / setFormatInfo()
     * -------------------------------------------------------------------- */

    @Test
    public void testGetSetFormatInfo_Nominal() {
        FormattingNode fn = node(1);
        assertNull("Initially formatInfo must be null", fn.getFormatInfo());

        FormatInfo fi = new FormatInfo(2, 5);
        fn.setFormatInfo(fi);
        assertSame("Getter should return the exact instance set via setter", fi, fn.getFormatInfo());
    }

    @Test
    public void testSetFormatInfo_Null() {
        FormattingNode fn = node(2);
        fn.setFormatInfo(null);               // explicitly set to null
        assertNull("FormatInfo should be null after setting null", fn.getFormatInfo());
    }

    /* -----------------------------------------------------------------------
     * 2. Tests for equals(Object)
     * -------------------------------------------------------------------- */

    @Test
    public void testEquals_Reflexive() {
        FormattingNode fn = node(3, "value");
        assertTrue("Object must be equal to itself", fn.equals(fn));
    }

    @Test
    public void testEquals_SymmetricAndConsistent() {
        FormattingNode a = node(4, "val");
        FormattingNode b = node(4, "val");
        assertTrue("a should equal b", a.equals(b));
        assertTrue("b should equal a (symmetry)", b.equals(a));
        // repeat to check consistency
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void testEquals_DifferentType() {
        FormattingNode fn = node(5);
        assertFalse("Should not be equal to null", fn.equals(null));
        assertFalse("Should not be equal to an object of another class",
                fn.equals("some string"));
    }

    @Test
    public void testEquals_DifferentSuperState() {
        // Node's equals compares type and value. Use different type/value.
        FormattingNode a = node(6, "x");
        FormattingNode b = node(7, "x"); // different type
        assertFalse("Different type should make equals() false", a.equals(b));

        FormattingNode c = node(6, "y"); // same type, different value
        assertFalse("Different value should make equals() false", a.equals(c));
    }

    @Test
    public void testEquals_BothFormatInfoNull() {
        FormattingNode a = node(8);
        FormattingNode b = node(8);
        // both have null formatInfo – equality should rely only on super state
        assertTrue("Both formatInfo null and same super state → equal", a.equals(b));
    }

    @Test
    public void testEquals_OneFormatInfoNull() {
        FormattingNode a = node(9);
        FormattingNode b = node(9);
        a.setFormatInfo(new FormatInfo(1, 3));
        // a has a FormatInfo, b has null → not equal
        assertFalse("One null formatInfo should break equality", a.equals(b));
        assertFalse("Symmetric case – b equals a should also be false", b.equals(a));
    }

    @Test
    public void testEquals_BothFormatInfoDifferent() {
        FormattingNode a = node(10);
        FormattingNode b = node(10);
        a.setFormatInfo(new FormatInfo(2, 4));
        b.setFormatInfo(new FormatInfo(2, 5)); // same min, different max
        assertFalse("Different FormatInfo instances should make equals() false", a.equals(b));
    }

    @Test
    public void testEquals_BothFormatInfoEqual() {
        FormattingNode a = node(11);
        FormattingNode b = node(11);
        FormatInfo fi = new FormatInfo(3, 6);
        a.setFormatInfo(fi);
        b.setFormatInfo(new FormatInfo(3, 6)); // equal but distinct instance
        assertTrue("Equal FormatInfo values should result in equals() true", a.equals(b));
    }

    /* -----------------------------------------------------------------------
     * 3. Tests for hashCode()
     * -------------------------------------------------------------------- */

    @Test
    public void testHashCode_ConsistencyWithEquals_NullFormatInfo() {
        FormattingNode a = node(12);
        FormattingNode b = node(12);
        assertTrue("Objects should be equal", a.equals(b));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_ConsistencyWithEquals_NonNullFormatInfo() {
        FormattingNode a = node(13);
        FormattingNode b = node(13);
        FormatInfo fi = new FormatInfo(4, 8);
        a.setFormatInfo(fi);
        b.setFormatInfo(new FormatInfo(4, 8));
        assertTrue("Objects with equal FormatInfo must be equal", a.equals(b));
        assertEquals("Equal objects must share hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_DifferentWhenFormatInfoDiffers() {
        FormattingNode a = node(14);
        FormattingNode b = node(14);
        a.setFormatInfo(new FormatInfo(1, 2));
        b.setFormatInfo(new FormatInfo(2, 3));
        // They are not equal, hashCodes are allowed to differ – we just verify they are not forced equal.
        assertNotEquals("Different FormatInfo should lead to different hashCodes (high probability)",
                a.hashCode(), b.hashCode());
    }

    /* -----------------------------------------------------------------------
     * 4. Edge‑case tests that involve FormatInfo construction failures
     * -------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testFormatInfo_valueOf_InvalidString() {
        // The static factory throws IllegalArgumentException for malformed input.
        FormatInfo.valueOf("invalid-format-spec");
    }

    @Test
    public void testFormatInfo_valueOf_ValidString() {
        // Example of a valid string according to Logback's spec: "5.10"
        // It means min=5, max=10 (leftPad=false, leftTruncate=false)
        FormatInfo fi = FormatInfo.valueOf("5.10");
        assertNotNull("valueOf should return a non‑null instance for a valid spec", fi);
        assertEquals(5, fi.getMin());
        assertEquals(10, fi.getMax());
        assertFalse(fi.isLeftPad());
        assertFalse(fi.isLeftTruncate());
    }

    /* -----------------------------------------------------------------------
     * 5. Defensive test – ensure that modifying the FormatInfo after setting it
     *    does not affect the FormattingNode’s stored reference (since the class
     *    stores the reference directly, the test simply proves the current
     *    behaviour, which is useful information for future maintainers).
     * -------------------------------------------------------------------- */

    @Test
    public void testSetFormatInfo_ReferenceBehaviour() {
        FormattingNode fn = node(15);
        FormatInfo fi = new FormatInfo(1, 2);
        fn.setFormatInfo(fi);
        // Mutate the original instance
        fi.setMin(99);
        // The node reflects the mutation because it holds the same reference.
        assertEquals("Node should reflect external mutation (reference semantics)", 99, fn.getFormatInfo().getMin());
    }
}
