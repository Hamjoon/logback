package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    /* -------------------------------------------------
     *  List of public methods in FormattingNode
     * -------------------------------------------------
     * public FormatInfo getFormatInfo()
     * public void setFormatInfo(FormatInfo formatInfo)
     * public boolean equals(Object o)
     * public int hashCode()
     * ------------------------------------------------- */

    /** Helper to create a FormattingNode with a given type and optional value. */
    private FormattingNode createNode(int type, Object value) {
        if (value == null) {
            return new FormattingNode(type);
        } else {
            return new FormattingNode(type, value);
        }
    }

    /* =======================
     *  Basic functionality tests
     * ======================= */

    @Test
    public void testGetSetFormatInfo() {
        FormattingNode node = new FormattingNode(1);
        assertNull("Initially formatInfo should be null", node.getFormatInfo());

        FormatInfo fi = new FormatInfo(2, 5);
        node.setFormatInfo(fi);
        assertSame("Getter should return the same instance set via setter", fi, node.getFormatInfo());
    }

    @Test
    public void testEqualsSameInstance() {
        FormattingNode node = new FormattingNode(2);
        assertTrue("Node should be equal to itself", node.equals(node));
    }

    @Test
    public void testEqualsWithNull() {
        FormattingNode node = new FormattingNode(2);
        assertFalse("Node should not be equal to null", node.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        FormattingNode node = new FormattingNode(2);
        Node other = new Node(2); // plain Node, not a FormattingNode
        assertFalse("FormattingNode must not be equal to a plain Node", node.equals(other));
    }

    @Test
    public void testEqualsSameSuperPropertiesSameFormatInfo() {
        // Both nodes have same type and same (null) value, and same FormatInfo
        FormattingNode n1 = new FormattingNode(3);
        FormattingNode n2 = new FormattingNode(3);
        FormatInfo fi = new FormatInfo(1, 10);
        n1.setFormatInfo(fi);
        n2.setFormatInfo(new FormatInfo(1, 10)); // different instance but equal content

        assertTrue("Nodes with equal super properties and equal FormatInfo should be equal", n1.equals(n2));
        assertTrue("Equality must be symmetric", n2.equals(n1));
    }

    @Test
    public void testEqualsSameSuperPropertiesDifferentFormatInfo() {
        FormattingNode n1 = new FormattingNode(4);
        FormattingNode n2 = new FormattingNode(4);
        n1.setFormatInfo(new FormatInfo(1, 5));
        n2.setFormatInfo(new FormatInfo(2, 5)); // min differs

        assertFalse("Nodes with different FormatInfo must not be equal", n1.equals(n2));
    }

    @Test
    public void testEqualsNullFormatInfoBoth() {
        FormattingNode n1 = new FormattingNode(5);
        FormattingNode n2 = new FormattingNode(5);
        // both formatInfo are null by default
        assertTrue("Both formatInfo null -> nodes should be equal when super equals", n1.equals(n2));
    }

    @Test
    public void testEqualsOneNullFormatInfo() {
        FormattingNode n1 = new FormattingNode(6);
        FormattingNode n2 = new FormattingNode(6);
        n2.setFormatInfo(new FormatInfo(0, 0));
        assertFalse("One node with null formatInfo, the other non‑null -> not equal", n1.equals(n2));
    }

    /* =======================
     *  hashCode consistency tests
     * ======================= */

    @Test
    public void testHashCodeConsistencyWithEquals() {
        FormattingNode n1 = new FormattingNode(7);
        FormattingNode n2 = new FormattingNode(7);
        FormatInfo fi = new FormatInfo(3, 8);
        n1.setFormatInfo(fi);
        n2.setFormatInfo(new FormatInfo(3, 8));

        assertTrue("Objects that are equal must have same hashCode", n1.equals(n2));
        assertEquals("Hash codes must be equal for equal objects", n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenFormatInfoDiffers() {
        FormattingNode n1 = new FormattingNode(8);
        FormattingNode n2 = new FormattingNode(8);
        n1.setFormatInfo(new FormatInfo(1, 2));
        n2.setFormatInfo(new FormatInfo(2, 2));

        // Not guaranteed by contract, but highly likely; we assert inequality to catch obvious bugs
        assertFalse("Objects not equal should preferably have different hashCodes", n1.equals(n2));
        assertNotEquals("Hash codes should differ when formatInfo differs", n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testHashCodeWhenFormatInfoIsNull() {
        FormattingNode n1 = new FormattingNode(9);
        FormattingNode n2 = new FormattingNode(9);
        // both formatInfo null
        assertEquals("Hash codes must be equal when both formatInfo are null and super state equal",
                n1.hashCode(), n2.hashCode());
    }

    /* =======================
     *  Edge case tests for FormatInfo handling
     * ======================= */

    @Test
    public void testSetFormatInfoWithComplexConfiguration() {
        FormattingNode node = new FormattingNode(10);
        FormatInfo complex = new FormatInfo(0, Integer.MAX_VALUE, true, true);
        node.setFormatInfo(complex);
        assertSame(complex, node.getFormatInfo());
        // Verify that the stored object retains its configuration
        assertTrue(complex.isLeftPad());
        assertTrue(complex.isLeftTruncate());
        assertEquals(Integer.MAX_VALUE, complex.getMax());
        assertEquals(0, complex.getMin());
    }

    @Test
    public void testEqualsAfterChangingFormatInfo() {
        FormattingNode node = new FormattingNode(11);
        FormattingNode same = new FormattingNode(11);
        FormatInfo fi1 = new FormatInfo(1, 3);
        FormatInfo fi2 = new FormatInfo(2, 3);
        node.setFormatInfo(fi1);
        same.setFormatInfo(fi1);
        assertTrue(node.equals(same));

        // mutate one node's formatInfo
        node.setFormatInfo(fi2);
        assertFalse("Changing formatInfo should break equality", node.equals(same));
    }

    @Test
    public void testEqualsWithDifferentValuesButSameType() {
        // Node's super equals likely checks value as well; we verify that differing values cause inequality
        FormattingNode n1 = new FormattingNode(12, "value1");
        FormattingNode n2 = new FormattingNode(12, "value2");
        assertFalse("Nodes with same type but different values must not be equal", n1.equals(n2));
    }
}
