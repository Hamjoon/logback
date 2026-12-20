package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */

    private FormattingNode createNode(int type) {
        return new FormattingNode(type);
    }

    private FormattingNode createNode(int type, Object value) {
        return new FormattingNode(type, value);
    }

    private FormattingNode createNodeWithFormatInfo(int type, Object value, FormatInfo fi) {
        FormattingNode node = new FormattingNode(type, value);
        node.setFormatInfo(fi);
        return node;
    }

    /* ----------------------------------------------------------------------
     * Tests for getFormatInfo() and setFormatInfo(FormatInfo)
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetFormatInfo_NonNull() {
        FormattingNode node = createNode(1);
        FormatInfo fi = new FormatInfo(2, 5, true, false);
        node.setFormatInfo(fi);
        assertSame("The retrieved FormatInfo should be the same instance that was set", fi, node.getFormatInfo());
    }

    @Test
    public void testSetAndGetFormatInfo_Null() {
        FormattingNode node = createNode(1);
        node.setFormatInfo(null);
        assertNull("getFormatInfo should return null after setting null", node.getFormatInfo());
    }

    /* ----------------------------------------------------------------------
     * Tests for equals(Object)
     * ---------------------------------------------------------------------- */

    @Test
    public void testEquals_SameInstance() {
        FormattingNode node = createNode(10);
        assertTrue("A node must be equal to itself", node.equals(node));
    }

    @Test
    public void testEquals_DifferentClass() {
        FormattingNode node = createNode(10);
        Node other = new Node(10); // different concrete class
        assertFalse("FormattingNode must not be equal to a plain Node", node.equals(other));
    }

    @Test
    public void testEquals_SuperEqualsFalse_DifferentType() {
        FormattingNode node = createNode(10);
        FormattingNode other = createNode(20); // different type -> super.equals should be false
        assertFalse("Nodes with different type should not be equal", node.equals(other));
    }

    @Test
    public void testEquals_SuperEqualsFalse_DifferentValue() {
        FormattingNode node = createNode(10, "value1");
        FormattingNode other = createNode(10, "value2"); // same type, different value
        assertFalse("Nodes with different value should not be equal", node.equals(other));
    }

    @Test
    public void testEquals_BothFormatInfoNull() {
        FormattingNode n1 = createNode(5);
        FormattingNode n2 = createNode(5);
        // both have null formatInfo
        assertTrue("Nodes with null formatInfo and same super state should be equal", n1.equals(n2));
    }

    @Test
    public void testEquals_OneFormatInfoNull() {
        FormattingNode n1 = createNode(5);
        FormattingNode n2 = createNodeWithFormatInfo(5, null, new FormatInfo(1, 2));
        assertFalse("Node with null formatInfo must not equal node with non‑null formatInfo", n1.equals(n2));
    }

    @Test
    public void testEquals_BothFormatInfoEqual() {
        FormatInfo fi = new FormatInfo(3, 8, false, true);
        FormattingNode n1 = createNodeWithFormatInfo(7, "val", fi);
        FormattingNode n2 = createNodeWithFormatInfo(7, "val", new FormatInfo(3, 8, false, true));
        assertTrue("Nodes with equal FormatInfo objects must be equal", n1.equals(n2));
    }

    @Test
    public void testEquals_BothFormatInfoNotEqual() {
        FormattingNode n1 = createNodeWithFormatInfo(7, "val", new FormatInfo(1, 4));
        FormattingNode n2 = createNodeWithFormatInfo(7, "val", new FormatInfo(2, 5));
        assertFalse("Nodes with different FormatInfo objects must not be equal", n1.equals(n2));
    }

    /* ----------------------------------------------------------------------
     * Tests for hashCode()
     * ---------------------------------------------------------------------- */

    @Test
    public void testHashCode_ConsistencyWithEquals_BothNullFormatInfo() {
        FormattingNode n1 = createNode(3);
        FormattingNode n2 = createNode(3);
        assertTrue("Objects that are equal must have same hashCode", n1.equals(n2));
        assertEquals("Hash codes must match for equal objects", n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testHashCode_ConsistencyWithEquals_NonNullFormatInfo() {
        FormatInfo fi = new FormatInfo(2, 6);
        FormattingNode n1 = createNodeWithFormatInfo(4, "abc", fi);
        FormattingNode n2 = createNodeWithFormatInfo(4, "abc", new FormatInfo(2, 6));
        assertTrue("Objects that are equal must be equal", n1.equals(n2));
        assertEquals("Hash codes must be equal for equal objects", n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testHashCode_DifferentWhenFormatInfoDiffers() {
        FormattingNode n1 = createNodeWithFormatInfo(4, "abc", new FormatInfo(1, 3));
        FormattingNode n2 = createNodeWithFormatInfo(4, "abc", new FormatInfo(5, 7));
        // They are not equal, hash codes may differ (no strict contract, but we check they are likely different)
        assertFalse("Objects with different FormatInfo should not be equal", n1.equals(n2));
        assertNotEquals("Hash codes should differ for non‑equal objects (best‑effort check)", n1.hashCode(), n2.hashCode());
    }

    /* ----------------------------------------------------------------------
     * Edge‑case: large min/max values and left‑pad / left‑truncate flags
     * ---------------------------------------------------------------------- */

    @Test
    public void testEquals_WithComplexFormatInfo() {
        FormatInfo fi1 = new FormatInfo(Integer.MAX_VALUE, Integer.MIN_VALUE, true, true);
        FormatInfo fi2 = new FormatInfo(Integer.MAX_VALUE, Integer.MIN_VALUE, true, true);
        FormattingNode n1 = createNodeWithFormatInfo(9, "complex", fi1);
        FormattingNode n2 = createNodeWithFormatInfo(9, "complex", fi2);
        assertTrue("Nodes with complex but equal FormatInfo must be equal", n1.equals(n2));
        assertEquals("Hash codes must also match", n1.hashCode(), n2.hashCode());
    }

    /* ----------------------------------------------------------------------
     * Defensive test: equals with null argument
     * ---------------------------------------------------------------------- */

    @Test
    public void testEquals_NullArgument() {
        FormattingNode node = createNode(1);
        assertFalse("equals(null) must return false", node.equals(null));
    }
}
