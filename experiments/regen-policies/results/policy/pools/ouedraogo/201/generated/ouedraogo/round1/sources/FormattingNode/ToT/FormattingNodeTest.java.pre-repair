package ch.qos.logback.core.pattern.parser;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;

public class FormattingNodeTest {

    /* Helper method to create a FormattingNode with given type, value and FormatInfo */
    private FormattingNode createNode(int type, Object value, FormatInfo fi) {
        FormattingNode node = (value == null) ? new FormattingNode(type) : new FormattingNode(type, value);
        node.setFormatInfo(fi);
        return node;
    }

    @Test
    public void testGetSetFormatInfo() {
        FormattingNode node = new FormattingNode(1);
        assertNull("Initial formatInfo should be null", node.getFormatInfo());

        FormatInfo fi = new FormatInfo(2, 5);
        node.setFormatInfo(fi);
        assertSame("Getter should return the same instance that was set", fi, node.getFormatInfo());

        // Change the FormatInfo after setting – ensure the node reflects the change
        fi.setMin(3);
        assertEquals("Getter should reflect modifications to the stored FormatInfo", 3, node.getFormatInfo().getMin());
    }

    @Test
    public void testEquals_SameSuperAndSameFormatInfo() {
        FormatInfo fi = new FormatInfo(1, 10);
        FormattingNode n1 = createNode(2, "value", fi);
        FormattingNode n2 = createNode(2, "value", new FormatInfo(1, 10)); // equal but distinct instance

        assertTrue("Nodes with same type, value and equal FormatInfo must be equal", n1.equals(n2));
        assertTrue("Symmetric equality", n2.equals(n1));
        assertEquals("Equal objects must have same hashCode", n1.hashCode(), n2.hashCode());
    }

    @Test
    public void testEquals_DifferentSuperProperties() {
        // Different type
        FormattingNode n1 = createNode(1, "value", null);
        FormattingNode n2 = createNode(2, "value", null);
        assertFalse("Nodes with different type must not be equal", n1.equals(n2));

        // Same type but different value
        FormattingNode n3 = createNode(1, "value1", null);
        FormattingNode n4 = createNode(1, "value2", null);
        assertFalse("Nodes with same type but different value must not be equal", n3.equals(n4));
    }

    @Test
    public void testEquals_DifferentFormatInfo() {
        FormattingNode n1 = createNode(3, "val", new FormatInfo(1, 5));
        FormattingNode n2 = createNode(3, "val", new FormatInfo(2, 5)); // different min
        assertFalse("Nodes with different FormatInfo must not be equal", n1.equals(n2));

        // One with null FormatInfo, other with non‑null
        FormattingNode n3 = createNode(3, "val", null);
        FormattingNode n4 = createNode(3, "val", new FormatInfo(1, 5));
        assertFalse("Null vs non‑null FormatInfo must make nodes unequal", n3.equals(n4));
    }

    @Test
    public void testEquals_NullAndDifferentClass() {
        FormattingNode node = new FormattingNode(5);
        assertFalse("Node must not be equal to null", node.equals(null));
        assertFalse("Node must not be equal to an object of another class", node.equals("some string"));
    }

    @Test
    public void testHashCode_ConsistencyWithEquals() {
        FormattingNode n1 = createNode(7, "abc", new FormatInfo(0, 0));
        FormattingNode n2 = createNode(7, "abc", new FormatInfo(0, 0));
        FormattingNode n3 = createNode(7, "abc", null);

        // n1 and n2 are equal → hashCodes must be equal
        assertEquals(n1, n2);
        assertEquals("Equal objects must have identical hashCode", n1.hashCode(), n2.hashCode());

        // n1 and n3 are not equal → hashCodes may differ (not required but we check they are indeed different)
        assertNotEquals("Objects that differ in FormatInfo should usually have different hashCodes", n1.hashCode(), n3.hashCode());
    }

    @Test
    public void testEquals_ReflexiveSymmetricTransitive() {
        FormattingNode a = createNode(9, "x", new FormatInfo(2, 4));
        FormattingNode b = createNode(9, "x", new FormatInfo(2, 4));
        FormattingNode c = createNode(9, "x", new FormatInfo(2, 4));

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric
        assertTrue("Symmetry 1", a.equals(b));
        assertTrue("Symmetry 2", b.equals(a));

        // Transitive
        assertTrue("Transitivity part 1", a.equals(b));
        assertTrue("Transitivity part 2", b.equals(c));
        assertTrue("Transitivity result", a.equals(c));
    }

    @Test
    public void testHashCode_UniqueWhenSuperDiffers() {
        FormattingNode n1 = new FormattingNode(1, "same");
        FormattingNode n2 = new FormattingNode(2, "same"); // different type
        FormattingNode n3 = new FormattingNode(1, "different"); // different value

        // Even if formatInfo is null for all, differing super state should affect hashCode
        assertNotEquals("Different type should yield different hashCode", n1.hashCode(), n2.hashCode());
        assertNotEquals("Different value should yield different hashCode", n1.hashCode(), n3.hashCode());
    }
}
